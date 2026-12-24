package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.PlayerDesignation
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.conditions.PlayerHasDesignation
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OkoyeMightyAndAdored = card("Okoye, Mighty and Adored") {
    manaCost = "{2}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Human Warrior Hero"
    power = 3
    toughness = 3
    oracleText = "When Okoye enters, you become the monarch.\n" +
        "At the beginning of combat on your turn, put a +1/+1 counter on target creature. Whenever that " +
        "creature attacks the monarch this turn, it gains double strike and trample until end of turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.BecomeMonarch()
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t) then Effects.GrantTriggeredAbility(
            TriggeredAbility.create(
                trigger = Triggers.self.attacks(),
                triggerRestriction = Conditions.All(
                    Conditions.SourceMatches(GameObjectFilter.Creature.attackingAnOpponent()),
                    PlayerHasDesignation(Player.DefendingPlayer, PlayerDesignation.MONARCH)
                ),
                effect = Effects.GrantKeyword(Keyword.DOUBLE_STRIKE, EffectTarget.Self) then
                    Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.Self)
            ), t
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "89"
        artist = "Aniekan Udofia"
        flavorText = "\"My king is merciful. I am not.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/8/18ee486e-dc25-4de7-a71f-f11fdf100176.jpg?1796744785"
    }
}
