package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.MayLookAtLinkedExile
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Grimoire Thief — Morningtide #35 (canonical printing)
 * {U}{U} · Creature — Merfolk Rogue 2/2
 *
 * Whenever this creature becomes tapped, exile the top three cards of target opponent's library
 * face down.
 * You may look at cards exiled with this creature.
 * {U}, Sacrifice this creature: Turn all cards exiled with this creature face up. Counter all
 * spells with those names.
 *
 * The tap trigger exiles face down into this creature's linked-exile pile, and the static
 * [MayLookAtLinkedExile] lets its controller look at that pile (the engine latches the look while
 * each card stays exiled — the 2013 rulings). The sacrifice is a cost, so the pile is read off the
 * card in the graveyard (Mindreaver's shape): `turnFaceUp` turns exactly this Thief's pile face up,
 * and the untargeted `CounterAllStackObjects(filter = sharingNameWithLinkedExile())` counters every
 * spell on the stack with one of those names, whoever controls it — either half of a split card
 * counts, and a face-down spell has no name.
 */
val GrimoireThief = card("Grimoire Thief") {
    manaCost = "{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Rogue"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature becomes tapped, exile the top three cards of target opponent's library face down.\n" +
        "You may look at cards exiled with this creature.\n" +
        "{U}, Sacrifice this creature: Turn all cards exiled with this creature face up. Counter all spells with those names."

    triggeredAbility {
        trigger = Triggers.self.becomesTapped()
        target(Targets.Opponent)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(3, Player.TargetOpponent))
            move(top, CardDestination.ToZone(Zone.EXILE), faceDown = FaceDownMode.HIDDEN, linkToSource = true)
        }
        description = "Whenever this creature becomes tapped, exile the top three cards of target opponent's library face down."
    }

    staticAbility {
        ability = MayLookAtLinkedExile
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.SacrificeSelf)
        effect = Effects.Pipeline {
            val pile = gather(CardSource.FromLinkedExile())
            turnFaceUp(pile)
            run(
                Effects.CounterAllStackObjects(
                    abilities = false,
                    filter = TargetFilter.SpellOnStack.sharingNameWithLinkedExile(),
                )
            )
        }
        description = "{U}, Sacrifice this creature: Turn all cards exiled with this creature face up. Counter all spells with those names."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "Randy Gallegos"
        imageUri = "https://cards.scryfall.io/normal/front/5/9/59c4dceb-6889-4a79-87c2-98952f3478bb.jpg?1783942799"
        ruling("2013-07-01", "Once a player gains control of Grimoire Thief, that player can look at all cards it exiled, even if those cards were exiled while someone else controlled Grimoire Thief.")
        ruling("2013-07-01", "Once a player is allowed to look at the exiled face-down cards, that player may continue to do so even after Grimoire Thief leaves the battlefield or another player gains control of it.")
        ruling("2008-04-01", "The only cards you turn face up are the cards exiled with the Grimoire Thief that was sacrificed.")
        ruling("2008-04-01", "The last ability counters all spells on the stack with any of the appropriate names, no matter who controls them.")
        ruling("2008-04-01", "If a split card is turned face up, the ability counters all spells with the same name as either side of that split card.")
    }
}
