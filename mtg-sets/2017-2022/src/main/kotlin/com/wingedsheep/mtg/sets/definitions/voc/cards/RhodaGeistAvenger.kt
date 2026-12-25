package com.wingedsheep.mtg.sets.definitions.voc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.TapReason
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RhodaGeistAvenger = card("Rhoda, Geist Avenger") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Soldier"
    power = 3
    toughness = 3
    oracleText = "Partner with Timin, Youthful Geist (When this creature enters, target player may put Timin into " +
        "their hand from their library, then shuffle.)\n" +
        "Vigilance\n" +
        "Whenever a creature an opponent controls becomes tapped, if it isn't being declared as an " +
        "attacker, put a +1/+1 counter on Rhoda."

    keywordAbility(KeywordAbility.partnerWith("Timin, Youthful Geist"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val player = target(Targets.Player)
        effect = Effects.ForEachPlayer(
            player.asPlayer,
            Effects.May(
                Patterns.Library.searchLibrary(
                    filter = GameObjectFilter.Any.named("Timin, Youthful Geist"),
                    count = 1,
                    destination = SearchDestination.HAND,
                    reveal = true,
                    shuffleAfter = true
                )
            )
        )
    }

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.opponentControls())
            .becomesTapped(exceptReason = TapReason.ATTACK)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "8"
        artist = "Randy Vargas"
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c434e774-c908-46b9-ba18-52e1efe092de.jpg?1783925007"
    }
}
