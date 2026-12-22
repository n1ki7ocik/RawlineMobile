package app.rawline.mobile.bg.carrier

import org.junit.Assert.*
import org.junit.Test

class VkRelayLoginTest {
    @Test fun cookieDoesNotInterruptTheVkIdLoginFlow() {
        assertTrue(VkRelayLogin.awaitingLogin("https://id.vk.ru/authorize"))
        assertTrue(VkRelayLogin.awaitingLogin("https://id.vk.com/auth"))
        assertFalse(VkRelayLogin.awaitingLogin("https://m.vk.ru/"))
    }
    @Test fun retriesMobileThenDesktopWithMatchingUserAgent() {
        assertEquals("https://m.vk.ru/login",VkRelayLogin.startUrl(0))
        assertEquals("https://m.vk.ru/",VkRelayLogin.startUrl(1))
        assertEquals("https://vk.ru/login",VkRelayLogin.startUrl(2))
        assertEquals("default",VkRelayLogin.userAgent("default",1))
        assertTrue(VkRelayLogin.userAgent("default",2).contains("Windows NT"))
    }
    @Test fun typedNumberCannotBreakOutOfTheScript() {
        assertTrue(VkRelayLogin.carryLogin("+7 000 111 22 33").endsWith("('+7 000 111 22 33')"))
        assertTrue(VkRelayLogin.carryLogin("+7');alert(1);('").endsWith("('+71')"))
    }
    @Test fun authorizeUrlIsTheOAuthVkComWindow() {
        // oauth.vk.ru and revoke=1 show VK ID's «Продолжить как …», which ends with HTTP 405.
        val uri = java.net.URI(VkRelayAccount.authorizeUrl("s"))
        assertEquals("oauth.vk.com", uri.host)
        assertEquals("https://oauth.vk.com/blank.html", java.net.URLDecoder.decode(uri.rawQuery.substringAfter("redirect_uri=").substringBefore('&'), "UTF-8"))
        assertTrue(uri.query.contains("display=mobile") && uri.query.contains("client_id=6287487") && uri.query.contains("scope=messages"))
        assertFalse(uri.query.contains("revoke"))
    }
    @Test fun theNewAddressStandsInWhenTheOldOneIsGone() {
        val old = VkRelayAccount.authorizeUrl("s")
        assertEquals(VkRelayAccount.authorizeUrl("s", "oauth.vk.ru"), VkRelayOAuth.nextHost(old))
        assertEquals(null, VkRelayOAuth.nextHost(VkRelayAccount.authorizeUrl("s", "oauth.vk.ru")))
        assertEquals(null, VkRelayOAuth.nextHost("https://vk.com/"))
        val asked = mutableListOf<String>()
        assertEquals("token", VkRelayOAuth.firstHost { asked += it; if (it == "oauth.vk.com") throw java.io.IOException("gone") else "token" })
        assertEquals(listOf("oauth.vk.com", "oauth.vk.ru"), asked)
        asked.clear()
        assertEquals("first", VkRelayOAuth.firstHost { asked += it; "first" })
        assertEquals(listOf("oauth.vk.com"), asked)
    }
}
