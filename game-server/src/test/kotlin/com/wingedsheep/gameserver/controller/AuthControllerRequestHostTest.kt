package com.wingedsheep.gameserver.controller

import com.wingedsheep.gameserver.auth.AuthSupport
import com.wingedsheep.gameserver.auth.EmailService
import com.wingedsheep.gameserver.auth.MagicLinkService
import com.wingedsheep.gameserver.session.SessionRegistry
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import jakarta.servlet.http.HttpServletRequest

/**
 * `request-login` forwards the request's Host to the magic-link service, which alone decides whether
 * it re-origins the link (allow-listed) or ignores it. The controller must not filter or rewrite it.
 */
class AuthControllerRequestHostTest : FunSpec({

    test("the request's Host header reaches the magic-link service verbatim") {
        val capturedHost = slot<String>()
        val magicLinks = mockk<MagicLinkService>()
        every { magicLinks.requestLogin(eq("a@b.co"), capture(capturedHost), any()) } returns "/login/verify?token=x"
        val c = AuthController(
            magicLinks, mockk<AuthSupport>(), mockk<EmailService>(relaxed = true),
            SessionRegistry(), mockk(), false,
        )
        val request = mockk<HttpServletRequest>()
        every { request.getHeader("Host") } returns "lan.example.test"

        c.requestLogin(AuthController.RequestLoginBody("a@b.co"), request)

        capturedHost.captured shouldBe "lan.example.test"
    }

    test("a request with no Host header forwards null and the service decides") {
        val magicLinks = mockk<MagicLinkService>()
        every { magicLinks.requestLogin(any(), any(), any()) } returns "/login/verify?token=x"
        val c = AuthController(
            magicLinks, mockk<AuthSupport>(), mockk<EmailService>(relaxed = true),
            SessionRegistry(), mockk(), false,
        )
        val request = mockk<HttpServletRequest>()
        every { request.getHeader("Host") } returns null

        c.requestLogin(AuthController.RequestLoginBody("a@b.co"), request)

        verify { magicLinks.requestLogin("a@b.co", null, any()) }
    }
})
