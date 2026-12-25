package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * The look is part of the enters ability (`lookableInExile`), so it belongs to the player who
 * controlled that ability and stays with them if someone else gains control of the Scepter.
 */
val JestersScepter = card("Jester's Scepter") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "When this artifact enters, exile the top five cards of target player's library face down. " +
        "You may look at those cards for as long as they remain exiled.\n" +
        "{2}, {T}, Put a card exiled with this artifact into its owner's graveyard: " +
        "Counter target spell if it has the same name as that card."

    triggeredAbility {
        trigger = Triggers.self.enters()
        target(Targets.Player)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(5, Player.TargetPlayer))
            move(
                top, CardDestination.ToZone(Zone.EXILE), faceDown = FaceDownMode.HIDDEN,
                linkToSource = true, lookableInExile = true
            )
        }
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{2}"),
            Costs.Tap,
            Costs.PutFromExileIntoGraveyard(filter = GameObjectFilter.Any.exiledWithSource()),
        )
        target(TargetFilter.SpellOnStack)
        effect = Effects.If(
            condition = Conditions.TargetMatchesFilter(
                GameObjectFilter.Any.sharingNameWith(EffectTarget.PutIntoGraveyardAsCost())
            ),
            then = Effects.CounterSpell(),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "137"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/7118c2e0-04d6-4a71-8ffd-b9365b154050.jpg?1783943319"
        ruling("2006-07-15", "You can see the cards that are exiled with Jester’s Scepter, but no one else can.")
        ruling("2006-07-15", "Because the cards that are exiled are not hidden to you, you can choose which one to put into its owner’s graveyard when you activate the second ability.")
        ruling("2006-07-15", "When Jester’s Scepter’s second ability is activated, any of the exiled cards may be put into its owner’s graveyard, and any spell may be targeted, whether or not the card and the spell have the same name. If they don’t have the same name, the effect does nothing. The spell’s controller and the owner of the card put into a graveyard this way may be different.")
        ruling("2006-07-15", "If half of a split card is cast (for example, Hit), and you put one of those split cards into its owner’s graveyard with Jester’s Scepter (for example, Hit/Run), the spell is countered.")
    }
}
