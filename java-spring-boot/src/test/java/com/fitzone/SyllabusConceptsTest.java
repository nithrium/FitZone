package com.fitzone;

import com.fitzone.model.Admin;
import com.fitzone.model.Member;
import com.fitzone.model.Trainer;
import com.fitzone.model.User;
import com.fitzone.oop.*;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SyllabusConceptsTest {

    @Test
    void testInheritanceAbstractClassAndPolymorphism() {
        User member = new Member("Rohan Sharma", "rohan@gmail.com", "9999999999", "hash");
        User trainer = new Trainer("Arjun Rathore", "arjun@gmail.com", "8888888888", "hash", "Strength", 5, null, "Bio");
        User admin = new Admin("Director", "admin@fitzone.local", "7777777777", "hash", "SUPER_ADMIN");

        assertEquals("MEMBER_PORTAL", member.getDashboardType());
        assertEquals("TRAINER_PORTAL", trainer.getDashboardType());
        assertEquals("ADMIN_PORTAL", admin.getDashboardType());
    }

    @Test
    void testStringHandlingAndValidation() {
        assertEquals("Rohan", MemberStringUtils.extractFirstName("Rohan Sharma"));
        assertEquals("Sharma", MemberStringUtils.extractLastName("Rohan Sharma"));
        assertEquals("Rohan_Sharma", MemberStringUtils.toHandleFormat("Rohan Sharma"));
        assertEquals("ROHAN SHARMA", MemberStringUtils.toUpperCaseName("Rohan Sharma"));
        assertEquals("rohan sharma", MemberStringUtils.toLowerCaseName("Rohan Sharma"));
        assertTrue(MemberStringUtils.isValidEmailDomain("rohan@gmail.com"));
        assertFalse(MemberStringUtils.isValidEmailDomain("rohan@unknown.xyz"));
        assertEquals(4, MemberStringUtils.countVowels("Rohan Sharma"));
    }

    @Test
    void testFileHandlingAndExceptions() throws IOException {
        Path tempFile = Files.createTempFile("fitzone_records", ".txt");
        try {
            GymRecordFileService fileService = new GymRecordFileService();
            fileService.writeRecords(tempFile.toString(), List.of("E101,Arjun,55000", "E102,Maya,60000"));
            List<String> lines = fileService.readRecords(tempFile.toString());
            assertEquals(2, lines.size());
            assertTrue(lines.get(0).contains("Arjun"));
            assertThrows(IOException.class, () -> fileService.readRecords(tempFile.toString() + ".missing"));
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    @Test
    void testCollectionsSortingSearchingAndArrayLoop() {
        GymStoreCatalog catalog = new GymStoreCatalog();
        catalog.addProduct(new GymStoreCatalog.SupplementProduct(102, "Whey Protein", 2499.0));
        catalog.addProduct(new GymStoreCatalog.SupplementProduct(101, "Creatine", 799.0));

        assertEquals("Creatine", catalog.findById(101).getName());
        assertEquals("Creatine", catalog.getAllSortedByName().get(0).getName());
        assertEquals(799.0, catalog.getAllSortedByPrice().get(0).getPrice());
        assertEquals(2, catalog.toArraySnapshot().length);

        assertTrue(catalog.removeById(101));
        assertNull(catalog.findById(101));
    }

    @Test
    void testStaticObjectTrackingLimit() {
        GymPassTracker.resetForTest();
        GymPassTracker first = GymPassTracker.getInstance("Pass-1");
        GymPassTracker second = GymPassTracker.getInstance("Pass-2");
        for (int i = 3; i <= 10; i++) {
            assertNotNull(GymPassTracker.getInstance("Pass-" + i));
        }
        assertNull(GymPassTracker.getInstance("Pass-11"));
        assertEquals(1, GymPassTracker.printCreationOrder(first));
        assertEquals(2, GymPassTracker.printCreationOrder(second));
        assertEquals("Pass-2", GymPassTracker.printContentByOrder(2));
        GymPassTracker.resetForTest();
    }

    @Test
    void testFactoryPattern() {
        WorkoutProgramFactory.WorkoutProgram p1 = WorkoutProgramFactory.getProgram("strength");
        WorkoutProgramFactory.WorkoutProgram p2 = WorkoutProgramFactory.getProgram("cardio");
        assertNotNull(p1);
        assertNotNull(p2);
        assertTrue(p1.getSpecifications().contains("Strength"));
        assertTrue(p2.getSpecifications().contains("Cardio"));
        assertNull(WorkoutProgramFactory.getProgram("unknown"));
    }

    @Test
    void testAdapterPattern() {
        PaymentGatewayAdapter.PaymentProcessor paypal =
                new PaymentGatewayAdapter.PayPalAdapter(new PaymentGatewayAdapter.PayPalAPI());
        PaymentGatewayAdapter.PaymentProcessor stripe =
                new PaymentGatewayAdapter.StripeAdapter(new PaymentGatewayAdapter.StripeAPI());

        assertTrue(paypal.pay(999.0).contains("PayPal"));
        assertTrue(stripe.pay(2499.0).contains("Stripe"));
    }

    @Test
    void testSingletonMessageQueueAndMultithreading() throws InterruptedException {
        GymNotificationQueue mq = GymNotificationQueue.getInstance();
        mq.reset();

        Thread r1 = new Thread(new GymNotificationQueue.Receiver(101));
        Thread r2 = new Thread(new GymNotificationQueue.Receiver(102));
        r1.start();
        r2.start();

        Thread s1 = new GymNotificationQueue.Sender(1, 101, "Membership Activated");
        Thread s2 = new GymNotificationQueue.Sender(2, 102, "Workout Plan Ready");
        Thread s3 = new GymNotificationQueue.Sender(3, 102, "Trainer Assigned");
        s1.start();
        s2.start();
        s3.start();
        s1.join();
        s2.join();
        s3.join();

        Thread.sleep(200);
        mq.sendMessage(GymNotificationQueue.Message.end());
        r1.join(2000);
        r2.join(2000);

        assertEquals(1, mq.getMessageCountForReceiver(101));
        assertEquals(2, mq.getMessageCountForReceiver(102));
        mq.reset();
    }
}
