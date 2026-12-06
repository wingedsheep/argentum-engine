package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Ruin Ghost
 * {1}{W}
 * Creature — Spirit
 * 1/1
 * {W}, {T}: Exile target land you control, then return it to the battlefield under your control.
 *
 * The same exile-then-return shape as [com.wingedsheep.mtg.sets.definitions.avr.cards.Cloudshift]:
 * the land returns under the ability's controller regardless of who owns it (the third ruling).
 */
val RuinGhost = card("Ruin Ghost") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spirit"
    oracleText = "{W}, {T}: Exile target land you control, then return it to the battlefield under your control."
    power = 1
    toughness = 1

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap)
        val land = target(TargetFilter.LandYouControl)
        effect = Effects.Exile(land) then Effects.PutOntoBattlefieldUnderYourControl(land)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "19"
        artist = "Jason A. Engle"
        flavorText = "The Forsaken Ones haunt the ruins that flicker in and out of the spirit realm. " +
            "Such sites are hard to find and even harder to loot."
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f0b60f10-0997-46ec-8914-f5cdde76cf75.jpg?1783942065"
        ruling("2010-03-01", "As Ruin Ghost's ability resolves, the targeted land is exiled, then immediately returned to the battlefield. The land that enters is a different permanent from the one that left. Any counters, Auras, and so on that were affecting the old land won't affect the new one. Any spells or abilities that were targeting the old land don't target the new one. Whether the old land was tapped or untapped has no bearing on the new one.")
        ruling("2010-03-01", "The returned land behaves like any other land that's put onto the battlefield. If it has an ability that says it enters tapped, it does so. (Otherwise it enters untapped.) If it has an \"enters\" triggered ability, that ability triggers.")
        ruling("2010-03-01", "The land returns under your control, regardless of who owns it.")
    }
}
