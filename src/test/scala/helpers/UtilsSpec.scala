package helpers

import io.circe.Json
import org.scalatest.matchers.should.Matchers
import org.scalatest.propspec.AnyPropSpec

class UtilsSpec extends AnyPropSpec with Matchers {

  /**
   * @target Utils.createTokenMap should reject partial substring networkType values and match exact profiles
   * @dependencies
   * - Configs.generalConfig
   * - TokensMap.readTokensFromFiles
   * @scenario
   * - call Utils.createTokenMap with partial substrings ("public", "launch", "pand") and an unknown name
   * - call Utils.createTokenMap with exact configured profiles ("public-launch", "pandora")
   * @expected
   * - partial substrings and unknown networkType return Json.Null
   * - exact configured profiles return non-null JSON with the requested version field
   */
  property("createTokenMap should reject partial substring networkType values and match exact profiles") {
    // Configs.generalConfig contains "public-launch" and "pandora".
    // Partial substrings must not match another deployment profile.
    Utils.createTokenMap("1.0.0", "public", saved = false) shouldBe Json.Null
    Utils.createTokenMap("1.0.0", "launch", saved = false) shouldBe Json.Null
    Utils.createTokenMap("1.0.0", "pand", saved = false) shouldBe Json.Null
    Utils.createTokenMap("1.0.0", "nonexistent", saved = false) shouldBe Json.Null

    // Exact networkType values must resolve cleanly with the requested version.
    val publicLaunch = Utils.createTokenMap("1.0.0", "public-launch", saved = false)
    publicLaunch should not be Json.Null
    publicLaunch.hcursor.get[String]("version") shouldBe Right("1.0.0")

    val pandora = Utils.createTokenMap("1.0.0", "pandora", saved = false)
    pandora should not be Json.Null
    pandora.hcursor.get[String]("version") shouldBe Right("1.0.0")
  }
}
