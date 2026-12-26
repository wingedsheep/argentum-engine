package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Color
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

val Eradicate = card("Eradicate") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Exile target nonblack creature. Search its controller's graveyard, hand, and library for all " +
        "cards with the same name as that creature and exile them. Then that player shuffles."

    spell {
        val t = target(TargetFilter(GameObjectFilter.Creature.notColor(Color.BLACK)))
        effect = Effects.Pipeline {
            val original = gather(CardSource.ChosenTargets)
            val originalName = storeCardName(original)
            val controller = storePlayer(Player.ControllerOf("target creature"))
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
        collectorNumber = "60"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0fad4607-c11d-4407-b5fa-bd34f74e41b3.jpg?1783946073"
        ruling("2012-05-01", "A face-down creature has no name, so no card can possibly share a name with it (not even other cards with no name). If you Eradicate a face-down creature you will still search its controller’s library, but you won’t be able to exile any cards from that library.")
        ruling("2005-02-01", "If you manage to turn a land (such as a Forest or Stalking Stones) into a creature, you can indeed use this effect on that basic land type. Eradicate’s exile effect only looks for cards by name, not type.")
        ruling("2005-02-01", "The copies must be found if they are in publicly viewable zones. Finding copies while searching private zones is optional.")
        ruling("2004-10-04", "Use the name of the card as it leaves the battlefield.")
        ruling("2004-10-04", "If a copy card is targeted by this effect, you get to look for another copy of the card it is copying. This is because a copy card actually takes on the name and initial characteristics of what it copies.")
        ruling("2004-10-04", "Does not exile other cards of the same name that are on the battlefield. Just from the graveyard, hand, and library.")
    }
}
