package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.namedFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.LookAudience
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val Scour = card("Scour") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Exile target enchantment. Search its controller's graveyard, hand, and library for all cards with " +
        "the same name as that enchantment and exile them. Then that player shuffles."

    spell {
        val t = target(TargetFilter.Enchantment)
        effect = Effects.Pipeline {
            val original = gather(CardSource.ChosenTargets)
            val originalName = storeCardName(original)
            val controller = storePlayer(Player.ControllerOf("target enchantment"))
            run(Effects.Exile(t))
            run(
                Effects.ForEachPlayer(
                    controller.asPlayers,
                    Effects.Pipeline {
                        val named = GameObjectFilter.Any.namedFromVariable(originalName)
                        val graveyard = gather(Zone.GRAVEYARD, Player.You, named)
                        val hidden = gather(
                            CardSource.FromMultipleZones(
                                zones = listOf(Zone.HAND, Zone.LIBRARY),
                                player = Player.You
                            ),
                            search = true,
                            searcher = Player.ControllerOfSource,
                            lookAudience = LookAudience.None
                        )
                        val found = chooseAnyNumber(
                            from = hidden,
                            chooser = Chooser.SourceController,
                            filter = named,
                            showAllCards = true,
                            alwaysPrompt = true,
                            prompt = "Choose cards with that name to exile",
                            selectedLabel = "Exile"
                        )
                        exile(graveyard)
                        exile(found)
                        run(Effects.ShuffleLibrary())
                    }
                )
            )
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "18"
        artist = "Eric Peterson"
        imageUri = "https://cards.scryfall.io/normal/front/c/a/cac5162e-39ea-4f01-92eb-182fe23c1608.jpg?1783946084"
        ruling("2005-02-01", "Scour can target and exile cards that aren’t always enchantments, but are enchantments when Scour is cast and resolves (such as creatures turned into enchantments by Soul Sculptor). Scour’s exile effect only looks for cards by name, not type.")
        ruling("2005-02-01", "The copies must be found if they are in publicly viewable zones. Finding copies while searching private zones is optional.")
        ruling("2004-10-04", "Does not exile other cards of the same name that are on the battlefield. Just from the graveyard, hand, and library.")
    }
}
