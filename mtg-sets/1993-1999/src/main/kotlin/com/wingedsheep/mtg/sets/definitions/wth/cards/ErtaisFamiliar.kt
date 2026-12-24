package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ErtaisFamiliar = card("Ertai's Familiar") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 2
    toughness = 2
    oracleText = "Phasing (This phases in or out before you untap during each of your untap steps. While it's " +
        "phased out, it's treated as though it doesn't exist.)\n" +
        "When this creature phases out or leaves the battlefield, mill three cards.\n" +
        "{U}: Until your next upkeep, this creature can't phase out."

    keywords(Keyword.PHASING)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.phasesOut(), Triggers.self.leaves())
        effect = Patterns.Library.mill(3)
    }

    activatedAbility {
        cost = Costs.Mana("{U}")
        effect = Effects.GrantKeyword(AbilityFlag.CANT_PHASE_OUT, EffectTarget.Self, Duration.UntilYourNextUpkeep)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Kipling West"
        imageUri = "https://cards.scryfall.io/normal/front/3/5/354c9de7-0cdf-4302-9d1a-ae17eca13053.jpg?1783946742"
        ruling("2008-04-01", "Activating the activated ability will prevent Ertai’s Familiar from phasing out for any reason, not just due to its own phasing ability.")
    }
}
