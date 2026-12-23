package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val MathasFiendSeeker = card("Mathas, Fiend Seeker") {
    manaCost = "{R}{W}{B}"
    colorIdentity = "WBR"
    typeLine = "Legendary Creature — Vampire"
    power = 3
    toughness = 3
    oracleText = "Menace\n" +
        "At the beginning of your end step, put a bounty counter on target creature an opponent controls. " +
        "For as long as that creature has a bounty counter on it, it has \"When this creature dies, each " +
        "opponent draws a card and gains 2 life.\""

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.AddCounters(CounterType.BOUNTY, 1, t) then Effects.GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.dies()
                effect = Effects.ForEachPlayer(Player.EachOpponent, Effects.DrawCards(1) then Effects.GainLife(2))
            },
            target = t,
            duration = Duration.WhileAffectedHasCounter(CounterType.BOUNTY),
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "42"
        artist = "Joe Slucher"
        flavorText = "\"All will know of your crimes.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/5/a5fc5dfc-ee07-4fd6-8d5d-55099752254a.jpg?1783935935"
        ruling("2017-08-25", "The opponents who each draw a card and gain 2 life are the opponents of the player who controlled the creature as it died. This may not be the player who controlled the creature when it received a bounty counter.")
        ruling("2017-08-25", "The target creature that gets a bounty counter still has the triggered ability it gains even if Mathas leaves the battlefield.")
        ruling("2017-08-25", "If Mathas's ability resolves two separate times targeting the same creature, that creature will have two instances of the triggered ability. Each triggers separately when that creature dies.")
        ruling("2017-08-25", "Creatures that receive a bounty counter other than from Mathas's ability resolving won't gain the triggered ability. Creatures that receive more than one bounty counter as Mathas's ability resolves (most likely due to Doubling Season) won't have the ability multiple times.")
    }
}
