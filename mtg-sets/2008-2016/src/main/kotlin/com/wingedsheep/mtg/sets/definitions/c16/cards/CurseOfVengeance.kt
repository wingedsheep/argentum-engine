package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CurseOfVengeance = card("Curse of Vengeance") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura Curse"
    oracleText = "Enchant player\n" +
        "Whenever enchanted player casts a spell, put a spite counter on this Aura.\n" +
        "When enchanted player loses the game, you gain X life and draw X cards, where X is the number of " +
        "spite counters on this Aura."

    auraTarget = Targets.Player

    triggeredAbility {
        trigger = Triggers.player(Player.EnchantedPlayer).casts()
        effect = Effects.AddCounters(CounterType.SPITE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.player(Player.EnchantedPlayer).losesGame()
        effect = Effects.Pipeline {
            val spite = storeNumber(DynamicAmounts.countersOnSelf(CounterType.SPITE))
            run(Effects.GainLife(spite.amount))
            run(Effects.DrawCards(spite.amount))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Bastien L. Deharme"
        imageUri = "https://cards.scryfall.io/normal/front/2/2/22e7d0e3-a87c-414f-8f12-314083539a2a.jpg?1783937089"
        ruling("2016-11-08", "Curse of Vengeance's first triggered ability resolves before the spell that caused it to trigger. The ability will resolve even if that spell is countered.")
        ruling("2016-11-08", "If you and the enchanted player both reach 0 or less life at the same time, you'll lose the game before Curse of Vengeance's second triggered ability gives you more life.")
    }
}
