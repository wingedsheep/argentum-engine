package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GuardianScalelord = card("Guardian Scalelord") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Dragon"
    power = 3
    toughness = 4
    oracleText = "Backup 1 (When this creature enters, put a +1/+1 counter on target creature. If that's another " +
        "creature, it gains the following abilities until end of turn.)\n" +
        "Flying\n" +
        "Whenever this creature attacks, return target nonland permanent card with mana value X or less " +
        "from your graveyard to the battlefield, where X is this creature's power."

    triggeredAbility {
        trigger = Triggers.self.enters()
        isBackup = true
        val recipient = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, recipient) then
            Effects.If(
                Conditions.Not(Conditions.TargetIsSource(0)),
                Effects.GrantKeyword(Keyword.FLYING, recipient) then
                Effects.GrantTriggeredAbility(
                    grantedTriggeredAbility {
                        trigger = Triggers.self.attacks()
                        val t = target(TargetFilter(GameObjectFilter.NonlandPermanent.manaValueAtMostDynamic(DynamicAmounts.sourcePower()).ownedByYou(), zone = Zone.GRAVEYARD))
                        effect = Effects.PutOntoBattlefieldFromGraveyard(t)
                    }, recipient
                )
            )
    }

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter(GameObjectFilter.NonlandPermanent.manaValueAtMostDynamic(DynamicAmounts.sourcePower()).ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.PutOntoBattlefieldFromGraveyard(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "16"
        artist = "Victor Adame Minguez"
        imageUri = "https://cards.scryfall.io/normal/front/9/4/94716d24-e8c6-4cd2-a3ac-20cdb929bfd4.jpg?1797747358"
        ruling("2023-04-14", "If a backup ability causes another creature to gain abilities, the creature with backup will still have those abilities.")
        ruling("2023-04-14", "The abilities that backup grants to the target creature are determined only once, at the time the ability triggers. They won't change if the permanent with backup loses any abilities before the backup ability resolves.")
        ruling("2023-04-14", "If a backup ability targets the creature with backup, that creature will get +1/+1 counters, but it won't gain additional abilities.")
        ruling("2023-04-14", "Backup confers only abilities that are actually printed below it. Any abilities that are gained by the permanent are ignored, including abilities gained due to a resolving spell or ability or copy effects.")
        ruling("2023-04-14", "If a permanent enters the battlefield as a copy of a card with a backup ability or a token is created that is a copy of that card, the order of the printed abilities is maintained.")
    }
}
