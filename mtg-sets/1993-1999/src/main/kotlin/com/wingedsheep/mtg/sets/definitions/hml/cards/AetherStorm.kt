package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PlayersCantCastSpells
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AetherStorm = card("Aether Storm") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Creature spells can't be cast.\n" +
        "Pay 4 life: Destroy this enchantment. It can't be regenerated. Any player may activate this ability."

    staticAbility {
        ability = PlayersCantCastSpells(affected = Player.Each, spellFilter = GameObjectFilter.Creature)
    }

    activatedAbility {
        cost = Costs.PayLife(4)
        effect = Effects.Destroy(EffectTarget.Self, noRegenerate = true)
        restrictions = listOf(ActivationRestriction.AnyPlayerMay)
        description = "Pay 4 life: Destroy this enchantment. It can't be regenerated. Any player may activate this ability."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "21"
        artist = "Mark Tedin"
        flavorText = "\"I do love the rain . . . but this storm feels somehow wrong, Taysir.\"\n—Daria"
        imageUri = "https://cards.scryfall.io/normal/front/c/e/ce479e91-7b21-4312-a3c0-950d9f6dc029.jpg?1783947299"
        ruling("2008-08-01", "Affects any spell with the type creature, including those with other types such as artifact or enchantment. This includes older cards with “summon” on their type line.")
        ruling("2004-10-04", "This does not stop a creature card from being put directly onto the battlefield by a spell or ability.")
    }
}
