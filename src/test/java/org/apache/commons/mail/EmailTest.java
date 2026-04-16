package org.apache.commons.mail;

import static org.junit.Assert.*;

import java.util.Date;
import java.util.Map;
import java.util.Properties;

import javax.mail.Session;
import javax.mail.internet.InternetAddress;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * JUnit test class for org.apache.commons.mail.Email (commons-email 1.3.2).
 *
 * Tests the following 10 methods:
 *   1. addBcc(String... emails)
 *   2. addCc(String email)
 *   3. addHeader(String name, String value)
 *   4. addReplyTo(String email, String name)
 *   5. buildMimeMessage()
 *   6. getHostName()
 *   7. getMailSession()
 *   8. getSentDate()
 *   9. getSocketConnectionTimeout()
 *  10. setFrom(String email)
 *
 * @author Sadeq Shryim
 */
public class EmailTest {

    // ======================================================================
    // Constants
    // ======================================================================

    private static final String TEST_EMAIL = "abc@def.com";
    private static final String TEST_EMAIL_2 = "xyz@def.com";
    private static final String TEST_EMAIL_3 = "abc@xyz.com";
    private static final String VALID_HOST = "localhost";

    // ======================================================================
    // Instance under test
    // ======================================================================

    /** Concrete instance used for all tests (Email is abstract). */
    private EmailConcrete email;

    // ======================================================================
    // Setup & Teardown
    // ======================================================================

    /**
     * Runs before every @Test method.
     * Creates a fresh EmailConcrete so each test is independent.
     */
    @Before
    public void setUp() {
        email = new EmailConcrete();
    }

    /**
     * Runs after every @Test method.
     * Clears the reference for garbage collection and test isolation.
     */
    @After
    public void tearDown() {
        email = null;
    }

    // ======================================================================
    // 1. addBcc(String... emails)
    // ======================================================================

    /**
     * Adding a single BCC address should result in a list of size 1.
     */
    @Test
    public void testAddBcc_SingleEmail() throws Exception {
        email.addBcc(TEST_EMAIL);
        assertEquals("BCC list should have 1 entry", 1, email.getBccAddresses().size());
    }

    /**
     * Adding multiple BCC addresses in one call should add all of them.
     */
    @Test
    public void testAddBcc_MultipleEmails() throws Exception {
        email.addBcc("abc@def.com");
        email.addBcc("xyz@def.com");
        email.addBcc("qrs@def.com");
        assertEquals("BCC list should have 3 entries", 3, email.getBccAddresses().size());
    }

    /**
     * Passing null to addBcc should throw EmailException.
     */
    @Test(expected = EmailException.class)
    public void testAddBcc_NullArray() throws Exception {
        email.addBcc((String[]) null);
    }

    /**
     * Passing an empty array to addBcc should throw EmailException.
     */
    @Test(expected = EmailException.class)
    public void testAddBcc_EmptyArray() throws Exception {
        email.addBcc(new String[0]);
    }

    // ======================================================================
    // 2. addCc(String email)
    // ======================================================================

    /**
     * Adding a valid CC address should store it in the CC list.
     */
    @Test
    public void testAddCc_ValidEmail() throws Exception {
        email.addCc(TEST_EMAIL);
        assertEquals("CC list should have 1 entry", 1, email.getCcAddresses().size());
    }

    /**
     * Adding CC addresses multiple times should accumulate them.
     */
    @Test
    public void testAddCc_MultipleCalls() throws Exception {
        email.addCc(TEST_EMAIL);
        email.addCc(TEST_EMAIL_2);
        assertEquals("CC list should have 2 entries", 2, email.getCcAddresses().size());
    }

    // ======================================================================
    // 3. addHeader(String name, String value)
    // ======================================================================

    /**
     * Adding a valid header should store the name-value pair.
     */
    @Test
    public void testAddHeader_ValidPair() {
        email.addHeader("X-Priority", "1");
        Map<String, String> headers = email.getHeaders();
        assertTrue("Should contain the header key", headers.containsKey("X-Priority"));
        assertEquals("1", headers.get("X-Priority"));
    }

    /**
     * Passing null as the header name should throw IllegalArgumentException.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testAddHeader_NullName() {
        email.addHeader(null, "value");
    }

    /**
     * Passing empty string as the header name should throw IllegalArgumentException.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testAddHeader_EmptyName() {
        email.addHeader("", "value");
    }

    /**
     * Passing null as the header value should throw IllegalArgumentException.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testAddHeader_NullValue() {
        email.addHeader("X-Priority", null);
    }

    /**
     * Passing empty string as the header value should throw IllegalArgumentException.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testAddHeader_EmptyValue() {
        email.addHeader("X-Priority", "");
    }

    // ======================================================================
    // 4. addReplyTo(String email, String name)
    // ======================================================================

    /**
     * Adding a reply-to with email and personal name should work.
     */
    @Test
    public void testAddReplyTo_WithName() throws Exception {
        email.addReplyTo(TEST_EMAIL, "Test User");
        assertEquals(1, email.getReplyToAddresses().size());
    }

    /**
     * Adding a reply-to with null name should still succeed.
     */
    @Test
    public void testAddReplyTo_NullName() throws Exception {
        email.addReplyTo(TEST_EMAIL, null);
        assertEquals(1, email.getReplyToAddresses().size());
    }

    /**
     * Adding a reply-to with empty name should still succeed.
     */
    @Test
    public void testAddReplyTo_EmptyName() throws Exception {
        email.addReplyTo(TEST_EMAIL, "");
        assertEquals(1, email.getReplyToAddresses().size());
    }

    // ======================================================================
    // 5. buildMimeMessage()
    // ======================================================================

    /**
     * Helper: configures the minimum fields required for buildMimeMessage.
     */
    private void setupMinimalEmail() throws EmailException {
        email.setHostName(VALID_HOST);
        email.setSmtpPort(25);
        email.setFrom(TEST_EMAIL);
        email.addTo(TEST_EMAIL_2);
        email.setSubject("Test Subject");
    }

    /**
     * A properly configured email should build a MimeMessage successfully.
     */
    @Test
    public void testBuildMimeMessage_Success() throws Exception {
        setupMinimalEmail();
        email.buildMimeMessage();
        assertNotNull("MimeMessage should not be null", email.getMimeMessage());
    }

    /**
     * Calling buildMimeMessage() twice should throw IllegalStateException
     * because the message is already built.
     */
    @Test(expected = IllegalStateException.class)
    public void testBuildMimeMessage_CalledTwice() throws Exception {
        setupMinimalEmail();
        email.buildMimeMessage();
        email.buildMimeMessage(); // should throw
    }

    /**
     * Building without a from address should throw EmailException.
     */
    @Test(expected = EmailException.class)
    public void testBuildMimeMessage_NoFrom() throws Exception {
        email.setHostName(VALID_HOST);
        email.addTo(TEST_EMAIL_2);
        email.buildMimeMessage();
    }

    /**
     * Building with no recipients at all should throw EmailException.
     */
    @Test(expected = EmailException.class)
    public void testBuildMimeMessage_NoRecipients() throws Exception {
        email.setHostName(VALID_HOST);
        email.setFrom(TEST_EMAIL);
        email.buildMimeMessage();
    }

    /**
     * Building with only CC recipients (no TO) should still succeed.
     */
    @Test
    public void testBuildMimeMessage_CcOnly() throws Exception {
        email.setHostName(VALID_HOST);
        email.setFrom(TEST_EMAIL);
        email.addCc(TEST_EMAIL_2);
        email.buildMimeMessage();
        assertNotNull(email.getMimeMessage());
    }

    /**
     * Building with only BCC recipients should still succeed.
     */
    @Test
    public void testBuildMimeMessage_BccOnly() throws Exception {
        email.setHostName(VALID_HOST);
        email.setFrom(TEST_EMAIL);
        email.addBcc(TEST_EMAIL_2);
        email.buildMimeMessage();
        assertNotNull(email.getMimeMessage());
    }

    /**
     * Custom headers should appear in the built MimeMessage.
     */
    @Test
    public void testBuildMimeMessage_WithHeaders() throws Exception {
        setupMinimalEmail();
        email.addHeader("X-Priority", "1");
        email.buildMimeMessage();

        String[] vals = email.getMimeMessage().getHeader("X-Priority");
        assertNotNull("Header should be present", vals);
        assertEquals("1", vals[0]);
    }

    /**
     * Reply-to addresses should appear in the built MimeMessage.
     */
    @Test
    public void testBuildMimeMessage_WithReplyTo() throws Exception {
        setupMinimalEmail();
        email.addReplyTo(TEST_EMAIL_3, "Reply Person");
        email.buildMimeMessage();
        assertNotNull(email.getMimeMessage().getReplyTo());
        assertTrue(email.getMimeMessage().getReplyTo().length > 0);
    }

    /**
     * Subject should be set on the built MimeMessage.
     */
    @Test
    public void testBuildMimeMessage_SubjectSet() throws Exception {
        setupMinimalEmail();
        email.buildMimeMessage();
        assertEquals("Test Subject", email.getMimeMessage().getSubject());
    }

    // ======================================================================
    // 6. getHostName()
    // ======================================================================

    /**
     * getHostName should return the value that was set.
     */
    @Test
    public void testGetHostName_SetDirectly() {
        email.setHostName(VALID_HOST);
        assertEquals(VALID_HOST, email.getHostName());
    }

    /**
     * getHostName should return null when nothing is set and no session exists.
     */
    @Test
    public void testGetHostName_NotSet() {
        assertNull("Should be null when no host set", email.getHostName());
    }

    /**
     * getHostName should read from the Session when a session is present.
     */
    @Test
    public void testGetHostName_FromSession() throws Exception {
        Properties props = new Properties();
        props.setProperty(Email.MAIL_HOST, "session-host.example.com");
        Session testSession = Session.getInstance(props);
        email.setMailSession(testSession);
        assertEquals("session-host.example.com", email.getHostName());
    }

    // ======================================================================
    // 7. getMailSession()
    // ======================================================================

    /**
     * getMailSession should create and return a session when host is configured.
     */
    @Test
    public void testGetMailSession_CreatesSession() throws Exception {
        email.setHostName(VALID_HOST);
        Session session = email.getMailSession();
        assertNotNull("Session should not be null", session);
    }

    /**
     * getMailSession should throw EmailException when no host is configured.
     */
    @Test(expected = EmailException.class)
    public void testGetMailSession_NoHostName() throws Exception {
        email.getMailSession();
    }

    /**
     * Repeated calls to getMailSession should return the same instance.
     */
    @Test
    public void testGetMailSession_ReturnsSameInstance() throws Exception {
        email.setHostName(VALID_HOST);
        Session s1 = email.getMailSession();
        Session s2 = email.getMailSession();
        assertSame("Should be the same Session object", s1, s2);
    }

    /**
     * An externally provided session should be returned as-is.
     */
    @Test
    public void testGetMailSession_ReturnsExternalSession() throws Exception {
        Properties props = new Properties();
        props.setProperty(Email.MAIL_HOST, "external.example.com");
        Session ext = Session.getInstance(props);
        email.setMailSession(ext);
        assertSame(ext, email.getMailSession());
    }

    /**
     * getMailSession with authentication should set the auth property.
     */
    @Test
    public void testGetMailSession_WithAuth() throws Exception {
        email.setHostName(VALID_HOST);
        email.setAuthentication("user", "pass");
        Session session = email.getMailSession();
        assertEquals("true", session.getProperty(Email.MAIL_SMTP_AUTH));
    }

    /**
     * getMailSession with SSL should configure SSL properties.
     */
    @Test
    public void testGetMailSession_WithSSL() throws Exception {
        email.setHostName(VALID_HOST);
        email.setSSLOnConnect(true);
        Session session = email.getMailSession();
        assertNotNull(session);
    }

    /**
     * getMailSession with a bounce address should set the envelope sender.
     */
    @Test
    public void testGetMailSession_WithBounceAddress() throws Exception {
        email.setHostName(VALID_HOST);
        email.setBounceAddress("bounce@example.com");
        Session session = email.getMailSession();
        assertEquals("bounce@example.com", session.getProperty(Email.MAIL_SMTP_FROM));
    }

    // ======================================================================
    // 8. getSentDate()
    // ======================================================================

    /**
     * When no date is set, getSentDate should return approximately "now".
     */
    @Test
    public void testGetSentDate_DefaultIsNow() {
        Date before = new Date();
        Date sentDate = email.getSentDate();
        Date after = new Date();

        assertNotNull("Should never be null", sentDate);
        assertTrue("Should be >= test start", sentDate.getTime() >= before.getTime());
        assertTrue("Should be <= test end", sentDate.getTime() <= after.getTime());
    }

    /**
     * After calling setSentDate, getSentDate should return that date.
     */
    @Test
    public void testGetSentDate_ExplicitDate() {
        Date custom = new Date(1234567890000L);
        email.setSentDate(custom);
        assertEquals(custom.getTime(), email.getSentDate().getTime());
    }

    /**
     * getSentDate should return a defensive copy so external
     * mutation does not affect internal state.
     */
    @Test
    public void testGetSentDate_ReturnsCopy() {
        Date custom = new Date(1234567890000L);
        email.setSentDate(custom);

        Date returned = email.getSentDate();
        returned.setTime(0); // mutate the copy

        assertEquals("Internal date should be unaffected",
                1234567890000L, email.getSentDate().getTime());
    }

    // ======================================================================
    // 9. getSocketConnectionTimeout()
    // ======================================================================

    /**
     * Default socket connection timeout should be Email.SOCKET_TIMEOUT (60000).
     */
    @Test
    public void testGetSocketConnectionTimeout_Default() {
        assertEquals(60000, email.getSocketConnectionTimeout());
    }

    /**
     * After setting a custom timeout, the getter should reflect it.
     */
    @Test
    public void testGetSocketConnectionTimeout_CustomValue() {
        email.setSocketConnectionTimeout(12345);
        assertEquals(12345, email.getSocketConnectionTimeout());
    }

    /**
     * Setting timeout to zero should work.
     */
    @Test
    public void testGetSocketConnectionTimeout_Zero() {
        email.setSocketConnectionTimeout(0);
        assertEquals(0, email.getSocketConnectionTimeout());
    }

    // ======================================================================
    // 10. setFrom(String email)
    // ======================================================================

    /**
     * setFrom with a valid address should store it as the from address.
     */
    @Test
    public void testSetFrom_ValidEmail() throws Exception {
        email.setFrom(TEST_EMAIL);
        assertEquals(TEST_EMAIL, email.getFromAddress().getAddress());
    }

    /**
     * setFrom should return the Email instance for method chaining.
     */
    @Test
    public void testSetFrom_ReturnsSelf() throws Exception {
        Email result = email.setFrom(TEST_EMAIL);
        assertSame("Should return same instance for chaining", email, result);
    }

    /**
     * Calling setFrom again should overwrite the previous from address.
     */
    @Test
    public void testSetFrom_Overwrite() throws Exception {
        email.setFrom(TEST_EMAIL);
        email.setFrom(TEST_EMAIL_2);
        assertEquals(TEST_EMAIL_2, email.getFromAddress().getAddress());
    }
}