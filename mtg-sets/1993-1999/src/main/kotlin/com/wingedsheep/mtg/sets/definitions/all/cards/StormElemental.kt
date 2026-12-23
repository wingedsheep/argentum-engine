package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StormElemental = card("Storm Elemental") {
    manaCost = "{5}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Elemental"
    power = 3
    toughness = 4
    oracleText = "Flying\n" +
        "{U}, Exile the top card of your library: Tap target creature with flying.\n" +
        "{U}, Exile the top card of your library: If the exiled card is a snow land, this creature gets " +
        "+1/+1 until end of turn."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.ExileTopOfLibrary(1))
        val creature = target(TargetFilter.Creature.withKeyword(Keyword.FLYING))
        effect = Effects.Tap(creature)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.ExileTopOfLibrary(1))
        effect = Effects.Pipeline {
            val exiled = gather(CardSource.ExiledAsCost)
            ifNotEmpty(exiled, filter = GameObjectFilter.Land.snow()) {
                run(Effects.ModifyStats(1, 1, EffectTarget.Self))
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "37"
        artist = "John Matson"
        imageUri = "https://cards.scryfall.io/normal/front/2/4/24de2b5e-78b1-490d-ac47-67f7076bc6b6.jpg?1783947191"
        ruling("2008-10-01", "Even though the two activated abilities have the same cost, they’re separate. You choose which one you’re activating before you exile the top card of your library (and see what it is).")
        ruling("2008-10-01", "If you activate Storm Elemental’s third ability and the exiled card is not a snow land, the ability has no effect.")
    }
}
