package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AmarantCoral = card("Amarant Coral") {
    manaCost = "{2}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Human Monk"
    power = 5
    toughness = 4
    oracleText = "Trample\n" +
        "Amarant Coral attacks each combat if able.\n" +
        "No Mercy — Whenever Amarant Coral deals combat damage to an opponent, it deals that much damage " +
        "to each other opponent."

    keywords(Keyword.TRAMPLE)

    staticAbility {
        ability = MustAttack()
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.Opponent)
        effect = Effects.Pipeline {
            val others = collectFrom(Player.EachOpponent) {
                storePlayer(onlyIf = Conditions.Not(Conditions.PlayerIs(Player.You, Player.TriggeringPlayer)))
            }
            run(Effects.DealDamage(DynamicAmounts.triggerDamageAmount(), EffectTarget.PlayerRef(others.asPlayers)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "457"
        artist = "Erion Makuo"
        flavorText = "\"I'm not here to help. I just want it to be fair.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/0/00ef8f06-dfcc-4ffa-a054-b0c81b39dcc0.jpg?1783904652"
        ruling("2025-10-02", "The damage dealt by Amarant Coral as a result of its last ability is not combat damage and therefore doesn't cause the ability to trigger again.")
        ruling("2025-10-02", "If Amarant Coral can't attack for any reason (such as being tapped or having come under your control that turn), then it doesn't attack. If there's a cost associated with having it attack, you're not forced to pay that cost, so it doesn't have to attack in that case either.")
    }
}
