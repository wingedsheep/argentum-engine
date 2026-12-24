package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Shocker = card("Shocker") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Insect"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature deals damage to a player, that player discards all the cards in their " +
        "hand, then draws that many cards."

    triggeredAbility {
        trigger = Triggers.self.dealsDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND, Player.TriggeringPlayer)
            discard(hand, player = Player.TriggeringPlayer)
            run(Effects.DrawCards(DynamicAmounts.distinctEntitiesIn(hand), EffectTarget.PlayerRef(Player.TriggeringPlayer)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "204"
        artist = "Thomas M. Baxa"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/90954848-af7e-47b3-82e7-9fedde6ad606.jpg?1783946623"
    }
}
