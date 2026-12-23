package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SoulBarrier = card("Soul Barrier") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Whenever an opponent casts a creature spell, this enchantment deals 2 damage to that player " +
        "unless they pay {2}."

    triggeredAbility {
        trigger = Triggers.anOpponent.casts(GameObjectFilter.Creature)
        val caster = EffectTarget.PlayerRef(Player.TriggeringPlayer)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana("{2}"),
            suffer = Effects.DealDamage(2, caster),
            player = caster,
            consequenceDescription = "take 2 damage"
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "103"
        artist = "Harold McNeill"
        flavorText = "\"There's more than one way to skin an Ouphe—or thwart a mage.\"\n—Gustha Ebbasdotter, Kjeldoran Royal Mage"
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9ad7fac7-db4d-45b2-aba6-16f4fd1a586f.jpg?1783947508"
        ruling("2008-04-01", "A “creature spell” is any spell with the type Creature, even if it has other types such as Artifact or Enchantment. Older cards of type Summon are also Creature spells.")
    }
}
