package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AetherBarrier = card("Aether Barrier") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Whenever a player casts a creature spell, that player sacrifices a permanent of their choice " +
        "unless they pay {1}."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts(GameObjectFilter.Creature)
        val caster = EffectTarget.PlayerRef(Player.TriggeringPlayer)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana("{1}"),
            player = caster,
            suffer = Effects.Sacrifice(GameObjectFilter.Permanent, target = caster),
            consequenceDescription = "sacrifice a permanent"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "David Martin"
        flavorText = "\"Creatures fade in and out of existence. It's an unfortunate side effect. The losses are tolerable.\"\n—Belbe"
        imageUri = "https://cards.scryfall.io/normal/front/3/6/36298f9f-12cc-43bd-adda-ccabd67a9568.jpg?1783945839"
    }
}
