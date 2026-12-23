package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GrinningTotem = card("Grinning Totem") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, {T}, Sacrifice this artifact: Search target opponent's library for a card and exile it. Then " +
        "that player shuffles. Until the beginning of your next upkeep, you may play that card. At the " +
        "beginning of your next upkeep, if you haven't played it, put it into its owner's graveyard."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap, Costs.SacrificeSelf)
        val opponent = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val library = gather(CardSource.FromZone(Zone.LIBRARY, opponent.asPlayer), search = true)
            val found = chooseExactly(1, from = library, prompt = "Search your opponent's library for a card to exile")
            val exiled = moveTracked(found, CardDestination.ToZone(Zone.EXILE, opponent.asPlayer))
            run(Effects.ShuffleLibrary(opponent))
            run(EmitLibrarySearchedEventEffect)
            run(Effects.GrantMayPlayFromExile(exiled, expiry = MayPlayExpiry.UntilControllerStep(Step.UPKEEP)))
            run(Effects.CreateDelayedTrigger(
                step = Step.UPKEEP,
                fireOnPlayer = EffectTarget.Controller,
                carry = listOf(exiled),
                effect = Effects.Pipeline {
                    val unplayed = filter(exiled, GameObjectFilter.Any.currentlyIn(Zone.EXILE))
                    toGraveyard(unplayed, player = Player.OwnerOf("it", exiled.asTarget))
                }
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "303"
        artist = "Donato Giancola"
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f3558ddf-2bc6-4870-bd24-2467d870ffe5.jpg?1783947042"
        ruling("2006-09-25", "You may choose to find any kind of card, including a land. You must exile a card (unless the opponent’s library is empty); you can’t fail to find anything.")
        ruling("2006-09-25", "“Until the beginning of your next upkeep” means the effect wears off as soon as your next upkeep starts. Your last chance to play the card is usually the End step of the player who immediately precedes you.")
        ruling("2006-09-25", "The exiled card is played using the normal rules for timing and priority for its card type, as well as any other applicable restrictions. You’ll have to pay its mana cost. The only thing that’s different is you’re casting it from the Exile zone.")
    }
}
