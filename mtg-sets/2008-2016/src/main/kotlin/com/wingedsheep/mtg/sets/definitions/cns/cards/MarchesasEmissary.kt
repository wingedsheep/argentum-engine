package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MarchesasEmissary = card("Marchesa's Emissary") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Rogue"
    power = 2
    toughness = 2
    oracleText = "Hexproof (This creature can't be the target of spells or abilities your opponents control.)\n" +
        "Dethrone (Whenever this creature attacks the player with the most life or tied for most life, put a +1/+1 counter on it.)"

    keywords(Keyword.HEXPROOF)

    triggeredAbility {
        trigger = Triggers.self.attacks(setOf(AttackPredicate.DefenderIsPlayer))
        triggerRestriction = Conditions.PlayerHasMostLife(Player.DefendingPlayer)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "21"
        artist = "Tyler Jacobson"
        flavorText = "\"The Black Rose doesn't tolerate weeds.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/6/567a2444-30c4-49aa-a1f4-b5f4fb98d6fa.jpg?1783939377"
        ruling("2014-05-29", "Once dethrone triggers, it doesn't matter what happens to the players' life totals before the ability resolves. You'll put a +1/+1 counter on the creature even if the defending player doesn't have the most life as the ability resolves.")
        ruling("2014-05-29", "In a Two-Headed Giant game, dethrone will trigger if the creature attacks either player on the team with the most life or tied for the most life.")
        ruling("2014-05-29", "The +1/+1 counter is put on the creature before blockers are declared.")
        ruling("2023-07-28", "Dethrone doesn't trigger if the creature attacks a planeswalker, even if its controller has the most life. The same is true if the creature attacks a battle, even if its protector has the most life.")
    }
}
