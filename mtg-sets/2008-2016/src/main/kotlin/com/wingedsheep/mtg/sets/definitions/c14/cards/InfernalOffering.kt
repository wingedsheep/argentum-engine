package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.references.Player

val InfernalOffering = card("Infernal Offering") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Choose an opponent. You and that player each sacrifice a creature. Each player who sacrificed a " +
        "creature this way draws two cards.\n" +
        "Choose an opponent. Return a creature card from your graveyard to the battlefield, then that " +
        "player returns a creature card from their graveyard to the battlefield."

    spell {
        val reanimate = Effects.Pipeline {
            val options = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, GameObjectFilter.Creature))
            val card = chooseExactly(1, from = options, prompt = "Choose a creature card to return")
            move(card, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
        }
        effect = Effects.Pipeline {
            run(Effects.ChooseOpponent("Choose an opponent to sacrifice a creature with you"))
            val caster = storePlayer()
            val participants = filter(Player.ActivePlayerFirst, Conditions.Any(
                Conditions.PlayerIs(Player.You, caster.asPlayers),
                Conditions.PlayerIs(Player.You, Player.ChosenOpponent),
            ))
            val selected = collectFrom(participants.asPlayers) {
                val candidates = gather(CardSource.ControlledPermanents(Player.You, GameObjectFilter.Creature, forSacrifice = true))
                chooseExactly(1, from = candidates, prompt = "Choose a creature to sacrifice", useTargetingUI = true)
            }
            val controllers = captureControllers(selected)
            val sacrificed = moveTracked(selected, CardDestination.ToZone(Zone.GRAVEYARD), moveType = MoveType.Sacrifice)
            forEachCaptured(sacrificed, original = selected, controllers = controllers) { run(Effects.DrawCards(2)) }
            run(Effects.ChooseOpponent("Choose an opponent to return a creature card after you"))
            run(reanimate)
            run(Effects.ForEachPlayer(Player.ChosenOpponent, reanimate))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Anthony Palumbo"
        imageUri = "https://cards.scryfall.io/normal/front/8/6/86e47496-5578-42a7-bddb-16d583c0c51c.jpg?1783938870"
        ruling("2014-11-07", "The sacrifice isn’t optional. If you control at least one creature, you must sacrifice one. If you control no creatures, you won’t sacrifice one and you won’t draw two cards. The same is true for the chosen opponent.")
        ruling("2014-11-07", "You choose the opponents for each effect as the spell resolves.")
        ruling("2014-11-07", "You choose which creature card you’re returning to the battlefield, then the chosen opponent chooses which creature card they are returning. These choices aren’t made until Infernal Offering resolves. Neither card is a target of Infernal Offering.")
        ruling("2014-11-07", "You may choose the same opponent for each of the effects, or you may choose different opponents. None of the affected players are targets of the spell.")
    }
}
