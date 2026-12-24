package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DeathGreetersChampion = card("Death-Greeter's Champion") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Warrior"
    power = 2
    toughness = 1
    oracleText = "Dash {3}{R} (You may cast this spell for its dash cost. If you do, it gains haste, and it's " +
        "returned from the battlefield to its owner's hand at the beginning of the next end step.)\n" +
        "Backup 1 (When this creature enters, put a +1/+1 counter on target creature. If that's another " +
        "creature, it gains the following ability until end of turn.)\n" +
        "Double strike"

    keywordAbility(KeywordAbility.dash("{3}{R}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        isBackup = true
        val recipient = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, recipient) then
            Effects.If(
                Conditions.Not(Conditions.TargetIsSource(0)),
                Effects.GrantKeyword(Keyword.DOUBLE_STRIKE, recipient)
            )
    }

    keywords(Keyword.DOUBLE_STRIKE)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Jason Rainville"
        imageUri = "https://cards.scryfall.io/normal/front/7/c/7cb2b582-1c45-4bb2-8aef-59a71a5a9e94.jpg?1783917284"
        ruling("2023-04-14", "If a backup ability targets the creature with backup, that creature will get +1/+1 counters, but it won't gain additional abilities.")
        ruling("2023-04-14", "If a permanent enters the battlefield as a copy of a card with a backup ability or a token is created that is a copy of that card, the order of the printed abilities is maintained.")
        ruling("2023-04-14", "If a backup ability causes another creature to gain abilities, the creature with backup will still have those abilities.")
        ruling("2023-04-14", "Backup confers only abilities that are actually printed below it. Any abilities that are gained by the permanent are ignored, including abilities gained due to a resolving spell or ability or copy effects.")
        ruling("2023-04-14", "The abilities that backup grants to the target creature are determined only once, at the time the ability triggers. They won't change if the permanent with backup loses any abilities before the backup ability resolves.")
    }
}
