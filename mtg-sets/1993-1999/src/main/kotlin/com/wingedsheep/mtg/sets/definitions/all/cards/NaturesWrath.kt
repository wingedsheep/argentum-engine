package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NaturesWrath = card("Nature's Wrath") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, sacrifice this enchantment unless you pay {G}.\n" +
        "Whenever a player puts an Island or blue permanent onto the battlefield, that player sacrifices " +
        "an Island or blue permanent of their choice.\n" +
        "Whenever a player puts a Swamp or black permanent onto the battlefield, that player sacrifices a " +
        "Swamp or black permanent of their choice."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.MayPay(
            cost = ManaCost.parse("{G}"),
            then = Effects.Nothing,
            otherwise = Effects.SacrificeTarget(EffectTarget.Self)
        )
        description = "At the beginning of your upkeep, sacrifice this enchantment unless you pay {G}."
    }

    for ((land, color) in listOf(Subtype.ISLAND to Color.BLUE, Subtype.SWAMP to Color.BLACK)) {
        val matching = GameObjectFilter.Land.withSubtype(land) or GameObjectFilter.Permanent.withColor(color)
        triggeredAbility {
            trigger = Triggers.a(matching).enters()
            effect = Effects.Sacrifice(matching, target = EffectTarget.PlayerRef(Player.TriggeringPlayer))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "98"
        artist = "Liz Danforth"
        imageUri = "https://cards.scryfall.io/normal/front/4/5/450759f0-5d60-4f05-9011-b0b66dbb06a7.jpg?1783947169"
        ruling("2008-10-01", "Nature's Wrath cares about who puts the permanent onto the battlefield, not under whose control the permanent enters.")
        ruling("2004-10-04", "A single permanent may cause both the second and third abilities to trigger. For example, Underground Sea is both an Island and a Swamp, and Skeleton Ship is both blue and black.")
    }
}
