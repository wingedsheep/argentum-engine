package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ManaRestriction

val KarolinaDeanRunaway = card("Karolina Dean, Runaway") {
    manaCost = "{3}{R}"
    colorIdentity = "WUBRG"
    typeLine = "Legendary Creature — Alien Hero"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "At the beginning of your first main phase, add {W}{U}{B}{R}{G}. This mana can't be spent to cast " +
        "spells from your hand."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.PRECOMBAT_MAIN)
        effect = Effects.AddMana(Color.WHITE, restriction = ManaRestriction.CannotCastSpellsFromHand) then
            Effects.AddMana(Color.BLUE, restriction = ManaRestriction.CannotCastSpellsFromHand) then
            Effects.AddMana(Color.BLACK, restriction = ManaRestriction.CannotCastSpellsFromHand) then
            Effects.AddMana(Color.RED, restriction = ManaRestriction.CannotCastSpellsFromHand) then
            Effects.AddMana(Color.GREEN, restriction = ManaRestriction.CannotCastSpellsFromHand)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "694"
        artist = "Jeff Dekal"
        flavorText = "\"I'm not hiding who I am anymore.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ecb8fc29-2d62-43ff-81b4-d035cc633688.jpg?1783903048"
    }
}
