package helpers

import io.circe.Json
import org.scalatest.matchers.should.Matchers
import org.scalatest.propspec.AnyPropSpec

class UtilsSpec extends AnyPropSpec with Matchers {

  property("createTokenMap matches networkType exactly instead of by substring") {
    // Configs.generalConfig contains "public-launch" and "pandora".
    // A partial substring such as "public" must not match "public-launch".
    Utils.createTokenMap("1.0.0", "public", saved = false) shouldBe Json.Null
    Utils.createTokenMap("1.0.0", "pand", saved = false) shouldBe Json.Null

    // Exact networkType must still resolve cleanly.
    val exact = Utils.createTokenMap("1.0.0", "public-launch", saved = false)
    exact should not be Json.Null
    exact.hcursor.get[String]("version") shouldBe Right("1.0.0")
  }
}
