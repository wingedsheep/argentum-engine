package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MjRisingStar = card("MJ, Rising Star") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Performer"
    power = 2
    toughness = 3
    oracleText = "Vigilance (Attacking doesn't cause this creature to tap.)\n" +
        "Whenever you gain life, put a +1/+1 counter on MJ."

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.you.gainsLife()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "773"
        artist = "Bachzim"
        flavorText = "\"Will they? Won't they? Find out next time, on the season finale of *Secret Hospital*.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/5/55428059-6222-470b-8d01-d398d763ffdb.jpg?1783903021"
        ruling("2025-09-19", "If you gain an amount of life \"for each\" of something or \"equal to the number\" of something, that life is gained as one event and MJ, Rising Star's ability triggers only once.")
        ruling("2025-09-19", "In a Two-Headed Giant game, life gained by your teammate won't cause MJ, Rising Star's ability to trigger, even though it caused your team's life total to increase.")
        ruling("2025-09-19", "The ability of MJ, Rising Star triggers just once for each life-gaining event, regardless of how much life is gained.")
        ruling("2025-09-19", "If MJ, Rising Star is dealt lethal damage at the same time that you gain life, she won't receive a counter from her ability in time to save her.")
        ruling("2025-09-19", "Each creature with lifelink dealing combat damage causes a separate life-gaining event. For example, if two creatures you control with lifelink deal combat damage at the same time, MJ, Rising Star's ability will trigger twice. However, if a single creature you control with lifelink deals combat damage to multiple creatures, players, planeswalkers, and/or battles at the same time (perhaps because it has trample or was blocked by more than one creature), the ability will trigger only once.")
    }
}
