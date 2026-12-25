package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ImpossibleMan = card("Impossible Man") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Alien Shapeshifter"
    power = 1
    toughness = 4
    oracleText = "Flying\n" +
        "{2}{U}: Impossible Man becomes a copy of another target permanent until end of turn, except his " +
        "name is Impossible Man."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{2}{U}")
        val t = target(TargetFilter.Permanent.other())
        effect = Effects.EachPermanentBecomesCopyOfTarget(
            target = t,
            affected = EffectTarget.Self,
            duration = Duration.EndOfTurn,
            exceptions = CopyExceptions(nameOverride = "Impossible Man"),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "625"
        artist = "David Palumbo"
        flavorText = "\"Everyone knows we Poppupians can turn ourselves into anything, just by thinking of it!\""
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fa305441-3fb7-4f59-8b39-984e931f9bcc.jpg?1783903073"
    }
}
