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

val Quash = card("Quash") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target instant or sorcery spell. Search its controller's graveyard, hand, and library for " +
        "all cards with the same name as that spell and exile them. Then that player shuffles."

    spell {
        target(TargetFilter.InstantOrSorcerySpellOnStack)
        effect = Effects.Pipeline {
            val original = gather(CardSource.ChosenTargets)
            val originalName = storeCardName(original)
            val controller = storePlayer(Player.ControllerOf("target spell"))
            run(Effects.CounterSpell())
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
        collectorNumber = "42"
        artist = "Don Hazeltine"
        imageUri = "https://cards.scryfall.io/normal/front/6/2/62019ac4-a5a1-4a8c-bfb4-96e818949bbe.jpg?1783946077"
        ruling("2005-02-01", "Quash can exile cards even if the spell countered was a copy of a spell. For example, if you Quash a Boomerang cast from an Isochron Scepter, you may search for and exile cards named Boomerang.")
        ruling("2005-02-01", "If Quash counters a spell that has had text spliced onto it, only the base spell may be exiled. For example, if you use Quash to counter a Kodama’s Might with a Glacial Ray spliced onto it, you may search for and exile only Kodama’s Might.")
        ruling("2005-02-01", "The copies must be found if they are in publicly viewable zones. Finding copies while searching private zones is optional.")
        ruling("2004-10-04", "It exiles the countered spell. This is because the first sentence puts the spell into the graveyard before you continue to the second sentence.")
        ruling("2004-10-04", "If the spell is not countered (because the spell it targets can’t be countered), then it does not get exiled but all the other copies in the graveyard, hand, and library are exiled.")
    }
}
