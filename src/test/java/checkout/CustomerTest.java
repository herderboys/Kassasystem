package checkout;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

public class CustomerTest {
    private final LocalDate date = LocalDate.of(2026, 10, 23);

    @Test
    void studentSeniorStatusCanBeToggled() {
        Customer customer = new Customer("Abbe", new Money(0));

        customer.setStudentSenior(true);
        assertTrue(customer.getStudentSenior());

        customer.setStudentSenior(false);
        assertFalse(customer.getStudentSenior());
    }

    @Test
    void customerIsNotStudentSeniorByDefault() {
        Customer customer = new Customer("Abbe", new Money(0));
        assertFalse(customer.getStudentSenior());
    }

    @Test
    void invalidCustomerDetailsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Customer(null, new Money(0)));
        assertThrows(IllegalArgumentException.class, () -> new Customer("", new Money(0)));
        assertThrows(IllegalArgumentException.class, () -> new Customer("   ", new Money(0)));
        assertThrows(IllegalArgumentException.class, () -> new Customer("Abbe", null));
    }

    @Test
    void missingMembershipCheckDateIsRejectedWithOrWithoutMembership() {
        Customer customer = new Customer("Abbe", new Money(0));
        assertThrows(IllegalArgumentException.class, () -> customer.hasValidMembershipOn(null));
        customer.setMembership(new Membership(date));
        assertThrows(IllegalArgumentException.class, () -> customer.hasValidMembershipOn(null));
    }

    @Test
    void customerHasNameAndMoneyWithoutMembership() {
        Money wallet = new Money(500);
        Customer customer = new Customer("Abbe", wallet);
        assertEquals("Abbe", customer.getName());
        assertSame(wallet, customer.getWallet());
        assertNull(customer.getMembership());
        assertFalse(customer.hasValidMembershipOn(date));
    }

    @Test
    void validMembershipCanBeLinked() {
        Customer customer = new Customer("Abbe", new Money(0));
        Membership membership = new Membership(date);

        customer.setMembership(membership);

        assertSame(membership, customer.getMembership());
        assertTrue(customer.hasValidMembershipOn(date));
    }

    @Test
    void deactivatedMembershipIsNotValidForCustomer() {
        Customer customer = new Customer("Abbe", new Money(0));
        Membership membership = new Membership(date);
        customer.setMembership(membership);

        membership.deactivate();

        assertFalse(customer.hasValidMembershipOn(date));
    }

    @Test
    void membershipCanBeReplacedWithExpiredMembership() {
        Customer customer = new Customer("Abbe", new Money(0));
        customer.setMembership(new Membership(date));
        Membership expiredMembership = new Membership(date.minusDays(1));

        customer.setMembership(expiredMembership);

        assertSame(expiredMembership, customer.getMembership());
        assertFalse(customer.hasValidMembershipOn(date));
    }

    @Test
    void membershipCanBeRemoved() {
        Customer customer = new Customer("Abbe", new Money(0));
        customer.setMembership(new Membership(date));

        customer.setMembership(null);

        assertNull(customer.getMembership());
        assertFalse(customer.hasValidMembershipOn(date));
    }
}
