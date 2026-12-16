package com.society360.service;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.society360.domain.auth.Role;
import com.society360.domain.auth.UserAccount;
import com.society360.domain.finance.Invoice;
import com.society360.domain.property.Building;
import com.society360.domain.property.Flat;
import com.society360.domain.property.Occupancy;
import com.society360.domain.property.Wing;
import com.society360.domain.society.Society;
import com.society360.dto.request.SimulatePaymentRequest;
import com.society360.repository.*;
import com.society360.security.CustomUserPrincipal;
import com.society360.security.TenantContextHolder;
import com.society360.service.payment.SimulatedPaymentGateway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Concurrency & privacy tests for payment execution:
 * 1. Two concurrent payment attempts on the same invoice yield strictly one success and one rejection.
 * 2. Payment requires an APPROVED occupancy belonging to the caller (even admins without flat occupancy fail).
 * 3. SimulatedPaymentGateway never logs payer VPA or card/account values.
 */
@SpringBootTest
@ActiveProfiles("dev")
class ConcurrentPaymentIntegrationTest {

    @Autowired
    private FinanceService financeService;

    @Autowired
    private SocietyRepository societyRepository;

    @Autowired
    private BuildingRepository buildingRepository;

    @Autowired
    private WingRepository wingRepository;

    @Autowired
    private FlatRepository flatRepository;

    @Autowired
    private UserAccountRepository userRepository;

    @Autowired
    private OccupancyRepository occupancyRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private TransactionTemplate txTemplate;

    private UUID createdSocietyId;
    private UUID createdFlatId;
    private UUID createdInvoiceId;
    private UUID createdOwnerId;
    private UUID createdAdminId;
    private UUID createdOccupancyId;

    @AfterEach
    void cleanup() {
        SecurityContextHolder.clearContext();
        TenantContextHolder.clear();
        txTemplate.executeWithoutResult(status -> {
            if (createdSocietyId != null) {
                paymentRepository.findBySocietyIdOrderByPaidAtDesc(createdSocietyId)
                        .forEach(paymentRepository::delete);
            }
            if (createdInvoiceId != null) {
                invoiceRepository.findById(createdInvoiceId).ifPresent(invoiceRepository::delete);
            }
            if (createdOccupancyId != null) {
                occupancyRepository.findById(createdOccupancyId).ifPresent(occupancyRepository::delete);
            }
            if (createdOwnerId != null) {
                userRepository.findById(createdOwnerId).ifPresent(userRepository::delete);
            }
            if (createdAdminId != null) {
                userRepository.findById(createdAdminId).ifPresent(userRepository::delete);
            }
            if (createdFlatId != null) {
                flatRepository.findById(createdFlatId).ifPresent(flatRepository::delete);
            }
            if (createdSocietyId != null) {
                wingRepository.findAll().stream()
                        .filter(w -> createdSocietyId.equals(w.getSocietyId()))
                        .forEach(wingRepository::delete);
                buildingRepository.findAllBySocietyId(createdSocietyId).forEach(buildingRepository::delete);
                societyRepository.findById(createdSocietyId).ifPresent(societyRepository::delete);
            }
        });
    }

    private UserAccount seedInvoiceFixture(String tag) {
        return txTemplate.execute(status -> {
            Society soc = new Society("CONC-" + tag, "Concurrency Towers " + tag, "REG-CONC-" + tag,
                    "10 Lock St", "Pune", "MH", "411001");
            soc.setStatus("ACTIVE");
            soc = societyRepository.save(soc);
            createdSocietyId = soc.getId();

            Building b = new Building("Lock Tower", 3, "Concurrent test");
            b.setSocietyId(soc.getId());
            b = buildingRepository.save(b);

            Wing w = new Wing(b.getId(), "Wing L");
            w.setSocietyId(soc.getId());
            w = wingRepository.save(w);

            Flat flat = new Flat(b.getId(), w.getId(), "L-101", 1, "2BHK", new BigDecimal("1100"));
            flat.setSocietyId(soc.getId());
            flat = flatRepository.save(flat);
            createdFlatId = flat.getId();

            UserAccount owner = new UserAccount(soc.getId(), "Concurrent Payer", "payer-" + tag + "@test.com",
                    "+919900112233", "hash", Role.FLAT_OWNER);
            owner.setStatus("ACTIVE");
            owner = userRepository.save(owner);
            createdOwnerId = owner.getId();

            UserAccount admin = new UserAccount(soc.getId(), "Unassigned Admin", "admin-nopay-" + tag + "@test.com",
                    "+919900112244", "hash", Role.SOCIETY_ADMIN);
            admin.setStatus("ACTIVE");
            admin = userRepository.save(admin);
            createdAdminId = admin.getId();

            Occupancy occ = new Occupancy(flat.getId(), owner.getId(), "OWNER", "https://example.org/deed.pdf");
            occ.setSocietyId(soc.getId());
            occ.setStatus("APPROVED");
            occ = occupancyRepository.save(occ);
            createdOccupancyId = occ.getId();

            Invoice inv = new Invoice(flat.getId(), "INV-CONC-" + tag, "DEC-2026",
                    new BigDecimal("3500.00"), LocalDate.now().plusDays(10), "Concurrent Test Dues");
            inv.setSocietyId(soc.getId());
            inv = invoiceRepository.save(inv);
            createdInvoiceId = inv.getId();

            return owner;
        });
    }

    @Test
    void twoConcurrentPaymentsYieldStrictlyOneSuccessAndNeverLogPayerAccount() throws Exception {
        UserAccount owner = seedInvoiceFixture(UUID.randomUUID().toString().substring(0, 8));
        final String sensitiveVpa = "private-secret-vpa@okicici";

        Logger gatewayLogger = (Logger) LoggerFactory.getLogger(SimulatedPaymentGateway.class);
        ListAppender<ILoggingEvent> listAppender = new ListAppender<>();
        listAppender.start();
        gatewayLogger.addAppender(listAppender);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch startGate = new CountDownLatch(1);
        AtomicInteger successes = new AtomicInteger();
        AtomicInteger failures = new AtomicInteger();

        try {
            Runnable paymentTask = () -> {
                try {
                    ready.countDown();
                    startGate.await();

                    CustomUserPrincipal principal = new CustomUserPrincipal(owner);
                    SecurityContextHolder.getContext().setAuthentication(
                            new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
                    TenantContextHolder.setTenantId(createdSocietyId);

                    financeService.simulatePayment(new SimulatePaymentRequest(createdInvoiceId, "UPI", sensitiveVpa));
                    successes.incrementAndGet();
                } catch (Exception ex) {
                    failures.incrementAndGet();
                } finally {
                    SecurityContextHolder.clearContext();
                    TenantContextHolder.clear();
                }
            };

            Future<?> f1 = pool.submit(paymentTask);
            Future<?> f2 = pool.submit(paymentTask);
            ready.await();
            startGate.countDown();
            f1.get();
            f2.get();

            assertEquals(1, successes.get(), "Exactly one concurrent payment must succeed");
            assertEquals(1, failures.get(), "Exactly one concurrent payment must fail");
            assertEquals(1L, paymentRepository.countBySocietyIdAndInvoiceId(createdSocietyId, createdInvoiceId));

            Invoice finalInvoice = invoiceRepository.findById(createdInvoiceId).orElseThrow();
            assertEquals("PAID", finalInvoice.getStatus());

            boolean leakedVpa = listAppender.list.stream()
                    .anyMatch(event -> event.getFormattedMessage().contains(sensitiveVpa));
            assertFalse(leakedVpa, "Gateway logs must never contain payer account or VPA");
        } finally {
            gatewayLogger.detachAppender(listAppender);
            pool.shutdownNow();
        }
    }

    @Test
    void paymentRejectedIfCallerLacksApprovedOccupancyOnInvoiceFlat() {
        seedInvoiceFixture(UUID.randomUUID().toString().substring(0, 8));
        UserAccount adminWithoutFlat = userRepository.findById(createdAdminId).orElseThrow();

        CustomUserPrincipal principal = new CustomUserPrincipal(adminWithoutFlat);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
        TenantContextHolder.setTenantId(createdSocietyId);

        assertThrows(AccessDeniedException.class, () ->
                financeService.simulatePayment(new SimulatePaymentRequest(createdInvoiceId, "UPI", "admin@upi")));
    }
}
