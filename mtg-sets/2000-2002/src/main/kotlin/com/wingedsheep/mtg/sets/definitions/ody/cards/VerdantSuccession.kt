package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VerdantSuccession = card("Verdant Succession") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever a green nontoken creature dies, that creature's controller may search their library for " +
        "a card with the same name as that creature, put it onto the battlefield, then shuffle."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.withColor(Color.GREEN).nontoken()).dies()
        effect = Effects.ForEachPlayer(Player.ControllerOfTriggeringEntity, Effects.May(
            Patterns.Library.searchLibrary(
                filter = GameObjectFilter.Any.sharingNameWith(EffectTarget.TriggeringEntity),
                destination = SearchDestination.BATTLEFIELD
            )
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "280"
        artist = "Edward P. Beard, Jr."
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bd3c78de-0c2a-441e-8912-ff920fc563ef.jpg?1783945208"
        ruling("2008-08-01", "If the creature was only a creature as the result of an animation effect, its controller still gets to search for a card with the same name. For example, if an animated Still Life is put into a graveyard, its controller gets to search their library for a card named Still Life.")
        ruling("2004-10-04", "You can choose not to find the card.")
    }
}
