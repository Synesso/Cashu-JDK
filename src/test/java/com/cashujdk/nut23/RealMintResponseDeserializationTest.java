package com.cashujdk.nut23;

import com.cashujdk.nut04.PostMintResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RealMintResponseDeserializationTest {

    private ObjectMapper mapper;

    @BeforeEach
    public void setUp() {
        mapper = new ObjectMapper();
    }

    @Test
    public void testDeserializePostMintQuoteBolt11ResponseFromRealMint() throws Exception {
        String realMintResponse = """
            {
              "quote": "qN99-w4kboBROghsoKPoMTWuFAL7BHM9BVYakuD2",
              "request": "lnbc1u1p54yf7t9qypqqqdqqxqrrsssp5pc2uu6grlas23tm582ctl04qg66sj5ltynkwrtl425qcp8hyvmwqpp59jyp59ft0x385glqnpjhffygy5yvlkvsmw3j5s2pprlzpqcu9fpsatdpydsjr636p82aaqhcn9leamz2tupqnllqqrwnyxsxfm3a88hpamx3z6d7sv5ucc79s4msjgffx7zkx45s4ksm8566846r7qeaazqpvrhu6t",
              "amount": 100,
              "unit": "sat",
              "state": "UNPAID",
              "expiry": 1766995419,
              "pubkey": null,
              "paid": false
            }
            """;

        PostMintQuoteBolt11Response response = mapper.readValue(
            realMintResponse,
            PostMintQuoteBolt11Response.class
        );

        assertEquals("qN99-w4kboBROghsoKPoMTWuFAL7BHM9BVYakuD2", response.quote);
        assertEquals("lnbc1u1p54yf7t9qypqqqdqqxqrrsssp5pc2uu6grlas23tm582ctl04qg66sj5ltynkwrtl425qcp8hyvmwqpp59jyp59ft0x385glqnpjhffygy5yvlkvsmw3j5s2pprlzpqcu9fpsatdpydsjr636p82aaqhcn9leamz2tupqnllqqrwnyxsxfm3a88hpamx3z6d7sv5ucc79s4msjgffx7zkx45s4ksm8566846r7qeaazqpvrhu6t", response.request);
        assertEquals(100, response.amount);
        assertEquals("sat", response.unit);
        assertEquals("UNPAID", response.state);
        assertEquals(1766995419, response.expiry);
    }

    @Test
    public void testDeserializePostMintQuoteBolt11ResponseWithPubkey() throws Exception {
        String responseWithPubkey = """
            {
              "quote": "test-quote-id",
              "request": "lnbc100n1...",
              "amount": 200,
              "unit": "sat",
              "state": "PAID",
              "expiry": 1766999999,
              "pubkey": "02a1b2c3d4e5f6..."
            }
            """;

        PostMintQuoteBolt11Response response = mapper.readValue(
            responseWithPubkey,
            PostMintQuoteBolt11Response.class
        );

        assertEquals("test-quote-id", response.quote);
        assertEquals(200, response.amount);
        assertEquals("PAID", response.state);
        assertNotNull(response.pubkey);
        assertEquals("02a1b2c3d4e5f6...", response.pubkey);
    }

    @Test
    public void testSerializePostMintQuoteBolt11Response() throws Exception {
        PostMintQuoteBolt11Response response = new PostMintQuoteBolt11Response(
            "sat",
            "test-quote",
            "lnbc...",
            100,
            "UNPAID",
            1766995419
        );

        String json = mapper.writeValueAsString(response);
        
        assertTrue(json.contains("\"quote\":\"test-quote\""));
        assertTrue(json.contains("\"amount\":100"));
        assertTrue(json.contains("\"state\":\"UNPAID\""));
        assertTrue(json.contains("\"unit\":\"sat\""));
    }

    @Test
    public void testRoundTripPostMintQuoteBolt11Response() throws Exception {
        PostMintQuoteBolt11Response original = new PostMintQuoteBolt11Response(
            "sat",
            "round-trip-quote",
            "lnbc1...",
            500,
            "PAID",
            1767000000
        );

        String json = mapper.writeValueAsString(original);
        PostMintQuoteBolt11Response deserialized = mapper.readValue(json, PostMintQuoteBolt11Response.class);

        assertEquals(original.quote, deserialized.quote);
        assertEquals(original.request, deserialized.request);
        assertEquals(original.amount, deserialized.amount);
        assertEquals(original.unit, deserialized.unit);
        assertEquals(original.state, deserialized.state);
        assertEquals(original.expiry, deserialized.expiry);
    }

    @Test
    public void testDeserializePostMintResponse() throws Exception {
        String realMintResponse = """
            {
              "signatures": [
                {
                  "amount": 1,
                  "id": "00500550f0494146",
                  "C_": "03a2b3c4d5e6f7..."
                },
                {
                  "amount": 2,
                  "id": "00500550f0494146",
                  "C_": "02b1c2d3e4f5a6..."
                }
              ]
            }
            """;

        PostMintResponse response = mapper.readValue(realMintResponse, PostMintResponse.class);

        assertNotNull(response.signatures);
        assertEquals(2, response.signatures.size());
        assertEquals(1, response.signatures.get(0).amount);
        assertEquals("00500550f0494146", response.signatures.get(0).keysetId);
    }

    @Test
    public void testDeserializePostMeltQuoteBolt11Response() throws Exception {
        String realMintResponse = """
            {
              "quote": "melt-quote-123",
              "request": "lnbc...",
              "amount": 50,
              "unit": "sat",
              "state": "UNPAID",
              "expiry": 1767001000,
              "fee_reserve": 10,
              "payment_preimage": null,
              "change": null
            }
            """;

        PostMeltQuoteBolt11Response response = mapper.readValue(
            realMintResponse,
            PostMeltQuoteBolt11Response.class
        );

        assertEquals("melt-quote-123", response.quote);
        assertEquals(50, response.amount);
        assertEquals("sat", response.unit);
        assertEquals("UNPAID", response.state);
        assertEquals(10, response.feeReserve);
        assertNull(response.paymentPreimage);
        assertNull(response.change);
    }

    @Test
    public void testDeserializePostMeltQuoteBolt11ResponseWithPreimage() throws Exception {
        String responseWithPreimage = """
            {
              "quote": "melt-quote-456",
              "request": "lnbc...",
              "amount": 75,
              "unit": "sat",
              "state": "PAID",
              "expiry": 1767002000,
              "fee_reserve": 5,
              "payment_preimage": "a1b2c3d4e5f6..."
            }
            """;

        PostMeltQuoteBolt11Response response = mapper.readValue(
            responseWithPreimage,
            PostMeltQuoteBolt11Response.class
        );

        assertEquals("PAID", response.state);
        assertEquals("a1b2c3d4e5f6...", response.paymentPreimage);
    }

    @Test
    public void testRoundTripPostMeltQuoteBolt11Response() throws Exception {
        PostMeltQuoteBolt11Response original = new PostMeltQuoteBolt11Response(
            "lnbc...",
            "test-melt-quote",
            100,
            "sat",
            15,
            "UNPAID",
            1767003000,
            null,
            null
        );

        String json = mapper.writeValueAsString(original);
        PostMeltQuoteBolt11Response deserialized = mapper.readValue(json, PostMeltQuoteBolt11Response.class);

        assertEquals(original.quote, deserialized.quote);
        assertEquals(original.amount, deserialized.amount);
        assertEquals(original.feeReserve, deserialized.feeReserve);
        assertEquals(original.state, deserialized.state);
    }
}
