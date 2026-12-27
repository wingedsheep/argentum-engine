package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.AfterResolveDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ToshiroUmezawa = card("Toshiro Umezawa") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Samurai"
    power = 2
    toughness = 2
    oracleText = "Bushido 1 (Whenever this creature blocks or becomes blocked, it gets +1/+1 until end of turn.)\n" +
        "Whenever a creature an opponent controls dies, you may cast target instant card from your graveyard. If that spell would be put into a graveyard, exile it instead."

    keywordAbility(KeywordAbility.bushido(1))

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.opponentControls()).dies()
        target(TargetFilter(GameObjectFilter.Instant.ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.Pipeline {
            val instant = gather(CardSource.ChosenTargets)
            run(Effects.May(
                Effects.CastFromCollection(instant, insteadOfGraveyard = AfterResolveDestination.EXILE),
                descriptionOverride = "You may cast target instant card from your graveyard. " +
                    "If that spell would be put into a graveyard, exile it instead."
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "89"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/0/e/0e767e07-febd-4025-bf03-d4d816bc1d3d.jpg?1783944194"
        ruling("2005-02-01", "You must still pay the mana cost of the target instant in your graveyard to cast it using Toshiro’s ability.")
        ruling("2011-01-01", "Creatures destroyed by an instant that you cast normally can cause a trigger that allows the instant to be cast again. For example, cast Terror on an opponent’s creature. The creature is destroyed, triggering Toshiro’s ability, and then the Terror is put into your graveyard. You can put Toshiro’s ability on the stack targeting the Terror and then recast it when the ability resolves.")
    }
}
