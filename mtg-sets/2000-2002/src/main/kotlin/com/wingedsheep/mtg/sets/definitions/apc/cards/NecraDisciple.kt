package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

val NecraDisciple = card("Necra Disciple") {
    manaCost = "{B}"
    colorIdentity = "WBG"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 1
    oracleText = "{G}, {T}: Add one mana of any color.\n" +
        "{W}, {T}: Prevent the next 1 damage that would be dealt to any target this turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G}"), Costs.Tap)
        effect = Effects.AddAnyColorMana()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap)
        val t = target(Targets.Any)
        effect = Effects.PreventNextDamage(1, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "44"
        artist = "Jeff Miracola"
        flavorText = "\"The darkness merely hides the light.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/e/ae7a771f-bd21-4388-857f-08160b24e26e.jpg?1783945348"
    }
}
