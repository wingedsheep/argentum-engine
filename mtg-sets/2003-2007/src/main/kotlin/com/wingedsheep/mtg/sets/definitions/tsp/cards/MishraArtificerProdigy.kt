package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Mishra, Artificer Prodigy
 * {1}{U}{B}{R}
 * Legendary Creature — Human Artificer
 * 4/4
 * Whenever you cast an artifact spell, you may search your graveyard, hand, and/or library for a
 * card with the same name as that spell and put it onto the battlefield. If you search your library
 * this way, shuffle.
 *
 * - "And/or" is Boonweaver Giant's choice of zones: only including the library has a rules
 *   consequence (the shuffle), so the options are all three zones, graveyard and hand, or none.
 * - "The same name as that spell" is the name it was cast with, so a spell countered in response
 *   still names its card.
 */
val MishraArtificerProdigy = card("Mishra, Artificer Prodigy") {
    manaCost = "{1}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Human Artificer"
    power = 4
    toughness = 4
    oracleText = "Whenever you cast an artifact spell, you may search your graveyard, hand, and/or library for a card with the same name as that spell and put it onto the battlefield. If you search your library this way, shuffle."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Artifact)
        val sameName = GameObjectFilter.Permanent.sharingNameWith(EffectTarget.TriggeringEntity)
        val prompt = "Choose a card with the same name to put onto the battlefield"
        effect = Effects.ChooseAction(
            listOf(
                EffectChoice(
                    "Search your graveyard, hand, and library",
                    Effects.Pipeline {
                        val cards = gather(
                            CardSource.FromMultipleZones(
                                zones = listOf(Zone.GRAVEYARD, Zone.HAND, Zone.LIBRARY),
                                player = Player.You,
                                filter = sameName,
                            ),
                            search = true,
                        )
                        val chosen = chooseUpTo(1, from = cards, prompt = prompt)
                        move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
                        run(Effects.ShuffleLibrary())
                        run(EmitLibrarySearchedEventEffect)
                    }
                ),
                EffectChoice(
                    "Search your graveyard and hand",
                    Effects.Pipeline {
                        val cards = gather(
                            CardSource.FromMultipleZones(
                                zones = listOf(Zone.GRAVEYARD, Zone.HAND),
                                player = Player.You,
                                filter = sameName,
                            )
                        )
                        val chosen = chooseUpTo(1, from = cards, prompt = prompt)
                        move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
                    }
                ),
                EffectChoice("Don't search", Effects.Nothing),
            )
        )
        description = "Whenever you cast an artifact spell, you may search your graveyard, hand, and/or library for a card with the same name as that spell and put it onto the battlefield. If you search your library this way, shuffle."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "243"
        artist = "Scott M. Fischer"
        flavorText = "A sojourn through time gave dark inspiration to one gifted young mind."
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d5deaec5-499d-4e19-b879-8bcd1dc35f3e.jpg?1783943201"
    }
}
