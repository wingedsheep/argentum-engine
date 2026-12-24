package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.references.Player

val DawnbreakReclaimer = card("Dawnbreak Reclaimer") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "At the beginning of your end step, choose a creature card in an opponent's graveyard, then that " +
        "player chooses a creature card in your graveyard. You may return those cards to the battlefield " +
        "under their owners' control."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.Pipeline {
            val theirs = gather(Zone.GRAVEYARD, Player.EachOpponent, GameObjectFilter.Creature)
            val ours = gather(Zone.GRAVEYARD, Player.You, GameObjectFilter.Creature)
            val first = chooseExactly(1, theirs, prompt = "Choose a creature card in an opponent's graveyard")
            ifNotEmpty(first) {
                val owners = captureControllers(first)
                val second = forEachPlayerAccumulating(owners.asPlayers) {
                    chooseExactly(1, ours, prompt = "Choose a creature card from the other graveyard")
                }
                // Both selections enter in the same event if the controller accepts.
                val chosen = gather(
                    Zone.GRAVEYARD, Player.Each,
                    GameObjectFilter.Any.withStatePredicate(StatePredicate.IsEntity(first.asTarget)) or
                        GameObjectFilter.Any.withStatePredicate(StatePredicate.IsEntity(second.asTarget)),
                )
                run(Effects.May(
                    Effects.Pipeline {
                        move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
                    },
                    prompt = "Return the chosen cards to the battlefield under their owners' control?",
                ))
            } orElse {
                // With no creature in any opponent's graveyard, choose who makes the second pick.
                ifNotEmpty(ours) {
                    val chosen = chooseExactly(
                        1, ours, chooser = Chooser.Opponent,
                        prompt = "Choose a creature card from the other graveyard",
                    )
                    run(Effects.May(
                        Effects.Pipeline {
                            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
                        },
                        prompt = "Return the chosen creature to the battlefield?",
                    ))
                }
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "2"
        artist = "Tyler Jacobson"
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e573c001-cc5b-483e-a76f-72896e22b917.jpg?1783938117"
        ruling("2015-11-04", "If any opponent has a creature card in their graveyard as Dawnbreak Reclaimer’s ability resolves, then you must choose one of those cards. You can’t choose a different opponent with no creature cards in their graveyard to avoid returning one of those cards.")
        ruling("2015-11-04", "If there are no creature cards in any opponent’s graveyard as Dawnbreak Reclaimer’s ability resolves, you’ll still have the option to return a creature card from your graveyard to the battlefield. You choose which opponent will choose a creature card in your graveyard.")
    }
}
