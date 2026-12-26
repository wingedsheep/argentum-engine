package com.wingedsheep.sdk.scripting

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Which card's text an ability is from, whatever its id was qualified by. */
class AbilityIdTest : FunSpec({

    val minted = AbilityIdScope.within("Circle of Protection: Red") { AbilityId.next() }

    test("a minted id names the card it was minted for, whose name may have a colon") {
        minted.printedOn shouldBe "Circle of Protection: Red"
    }
    test("qualified once or twice, or as a grant, it is another id of the same card") {
        val granted = minted.qualifiedBy("granted_e12_g3")
        granted shouldNotBe minted
        granted.printedOn shouldBe minted.printedOn
        granted.qualifiedBy("copy:3").printedOn shouldBe minted.printedOn
    }
    test("a named id is of no card, also when qualified") {
        AbilityId("flanking").printedOn shouldBe null
        AbilityId.classLevelUp(2).qualifiedBy("granted_e12_g3").printedOn shouldBe null
    }
})
