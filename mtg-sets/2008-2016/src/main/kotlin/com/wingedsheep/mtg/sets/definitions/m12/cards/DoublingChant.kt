package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Doubling Chant — {5}{G} Sorcery (M12 #170).
 *
 * One optional search per creature you control (snapshotted when the spell resolves), each for a
 * creature card sharing that creature's *projected* name — a Clone copying a Bear finds a Bear.
 * `forEachInGroupAccumulating` hands the body every card earlier searches already found, so two
 * Grizzly Bears find two different Bears rather than the same one twice. Every found card enters
 * at once after the loop, then you shuffle once.
 */
val DoublingChant = card("Doubling Chant") {
    manaCost = "{5}{G}"
    typeLine = "Sorcery"
    oracleText = "For each creature you control, you may search your library for a creature card " +
        "with the same name as that creature. Put those cards onto the battlefield, then shuffle."

    spell {
        effect = Effects.Pipeline {
            val found = forEachInGroupAccumulating(GroupFilter(GameObjectFilter.Creature.youControl())) { soFar ->
                // The card this creature's optional search found — the May runs its own (inline)
                // pipeline, so its handle is captured here and returned to the loop.
                var pick: CollectionSlot? = null
                run(
                    Effects.May(
                        effect = Effects.Pipeline {
                            val sameName = gather(
                                CardSource.FromZone(
                                    Zone.LIBRARY,
                                    Player.You,
                                    GameObjectFilter.Creature.sharingNameWith(EffectTarget.IterationEntity)
                                ),
                                search = true
                            )
                            pick = chooseUpTo(
                                1,
                                from = exclude(sameName, soFar),
                                prompt = "Search for a creature card with the same name"
                            )
                            run(EmitLibrarySearchedEventEffect)
                        },
                        prompt = "Search your library for a creature card with the same name as this creature?"
                    )
                )
                checkNotNull(pick)
            }
            move(found, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            run(Effects.ShuffleLibrary())
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "170"
        artist = "Wayne England"
        flavorText = "What's scarier than one of every beast in the forest?"
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f71dc232-9b7e-4c0e-ac05-8e48b4936aa9.jpg?1783941065"
        ruling(
            "2011-09-22",
            "The cards you find in your library must be creature cards. For example, you can't put a land card onto " +
                "the battlefield even if it has the same name as a land you control that's also a creature (perhaps " +
                "because of an ability of that land)."
        )
        ruling(
            "2011-09-22",
            "If you control a creature whose name has been changed by an effect (for example, a Clone that's copying " +
                "another creature), you'll search for a card with the new name, not one with the original name."
        )
        ruling(
            "2011-09-22",
            "If you control no creatures when Doubling Chant resolves, you may still search your library and you " +
                "must shuffle your library."
        )
    }
}
