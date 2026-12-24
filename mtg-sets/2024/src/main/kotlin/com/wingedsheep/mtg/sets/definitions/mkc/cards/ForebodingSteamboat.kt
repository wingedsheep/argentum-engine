package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ForebodingSteamboat = card("Foreboding Steamboat") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Artifact — Vehicle"
    power = 5
    toughness = 7
    oracleText = "When this Vehicle enters, each player chooses two nontoken, non-Vehicle creatures they control. " +
        "Exile them until this Vehicle leaves the battlefield.\n" +
        "Whenever this Vehicle attacks, put a card exiled with it into its owner's graveyard. If you do, " +
        "investigate.\n" +
        "Crew 2"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val chosen = collectFrom(Player.Each) {
                val options = gather(CardSource.ControlledPermanents(
                    filter = GameObjectFilter.Creature.nontoken().notSubtype(Subtype.VEHICLE),
                ))
                chooseExactly(2, options, prompt = "Choose two nontoken, non-Vehicle creatures to exile")
            }
            run(Effects.ForEachInCollection(chosen, Effects.MoveUntilSourceLeaves(EffectTarget.IterationEntity, Zone.EXILE)))
        }
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val exiled = gather(CardSource.FromLinkedExile())
            val chosen = chooseExactly(1, exiled, prompt = "Put an exiled card into its owner's graveyard")
            val moved = moveTracked(chosen, CardDestination.ToZone(Zone.GRAVEYARD), unlinkFromSource = true)
            ifNotEmpty(moved) { run(Effects.Investigate()) }
        }
    }

    keywordAbility(KeywordAbility.crew(2))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Josu Solano"
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cbd9a0cb-e1ea-446e-aa57-4305d4b3b92e.jpg?1783913045"
        ruling("2024-02-02", "Clue is an artifact type. Even though it appears on some cards with other permanent types, it's never a creature type, a land type, or anything but an artifact type.")
        ruling("2024-02-02", "If Foreboding Steamboat leaves the battlefield before its first triggered ability resolves, the chosen creatures won't be exiled at all.")
        ruling("2024-02-02", "Some spells and abilities that investigate may require targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won't resolve. You won't create any Clue tokens.")
        ruling("2024-02-02", "Some abilities trigger \"whenever you sacrifice a Clue\". Those abilities trigger whenever you sacrifice a Clue for any reason, not just to activate a Clue's activated ability.")
        ruling("2024-02-02", "You can't sacrifice a Clue to pay multiple costs. For example, you can't sacrifice a Clue token to activate its own ability and also to activate Alquist Proft, Master Sleuth's ability.")
        ruling("2024-02-02", "If an effect refers to a Clue, it means any Clue artifact, not just a Clue artifact token. For example, you can sacrifice Wrench to pay for Alquist Proft, Master Sleuth's activated ability.")
        ruling("2024-02-02", "Starting with the player whose turn it is, each player in turn order chooses two nontoken, non-Vehicle creatures they control, then all the creatures chosen by all players are exiled at the same time. Players get to know the choices made by players who chose before them.")
    }
}
