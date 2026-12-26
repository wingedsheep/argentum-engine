package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val IceCave = card("Ice Cave") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Whenever a player casts a spell, any other player may pay that spell's mana cost. If a player " +
        "does, counter the spell. (Mana cost includes color.)"

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts()
        effect = Effects.AnyPlayerMayPayManaCostOf(
            spell = EffectTarget.TriggeringEntity,
            except = Player.TriggeringPlayer,
            consequence = Effects.CounterTriggeringSpell()
        )
        description = "Whenever a player casts a spell, any other player may pay that spell's mana cost. " +
            "If a player does, counter the spell."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Jerry Tiritilli"
        flavorText = "Even the oppressive cold of the cave could not temper Eladamri's ire."
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fc2877c2-4426-4c07-92a2-8ba5107d5e7e.jpg?1783945353"
        ruling("2004-10-04", "The mana cost does not include cost increases or reductions.")
    }
}
