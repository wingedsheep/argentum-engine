package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.references.Player

val NecromanticSelection = card("Necromantic Selection") {
    manaCost = "{4}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Destroy all creatures, then return a creature card put into a graveyard this way to the " +
        "battlefield under your control. It's a black Zombie in addition to its other colors and types. " +
        "Exile Necromantic Selection."

    spell {
        selfExile()
        effect = Effects.Pipeline {
            val creatures = gather(GameObjectFilter.Creature, player = Player.Each)
            val destroyed = moveTracked(creatures, CardDestination.ToZone(Zone.GRAVEYARD), moveType = MoveType.Destroy)
            val chosen = chooseExactly(
                1,
                from = destroyed,
                filter = GameObjectFilter.Creature.nontoken().currentlyIn(Zone.GRAVEYARD),
                prompt = "Return a creature card destroyed this way under your control",
            )
            move(
                chosen,
                CardDestination.ToZone(Zone.BATTLEFIELD, Player.You),
                entersWith = EntersWithCharacteristics(
                    addedColors = setOf(Color.BLACK),
                    addedSubtypes = setOf(Subtype("Zombie")),
                ),
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26"
        artist = "Dave Kendall"
        flavorText = "It shambled from the cloud of ash and bone dust, undeterred by its own extinction."
        imageUri = "https://cards.scryfall.io/normal/front/9/4/9462680e-b83d-44cc-a7a6-505fbc69ab41.jpg?1783938869"
        ruling("2014-11-07", "If the creature is normally colorless, it will simply become black. It can't be both black and colorless.")
        ruling("2014-11-07", "Necromantic Selection doesn't overwrite any of the creature's colors or types. Rather, it adds another color and another creature type.")
    }
}
