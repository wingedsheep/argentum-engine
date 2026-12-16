package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Bitter Ordeal — Future Sight #80
 * {2}{B} · Sorcery
 * Search target player's library for a card and exile it. Then that player shuffles.
 * Gravestorm (When you cast this spell, copy it for each permanent put into a graveyard this
 * turn. You may choose new targets for the copies.)
 *
 * Gravestorm (CR 702.69) is a cast trigger that functions on the stack — Show of Confidence's
 * shape: [Triggers.self] `isCast()` copies the triggering spell once per permanent put into a
 * graveyard from the battlefield this turn, game-wide and tokens included. The count is read as
 * the trigger resolves. Each copy may pick a new target player and runs its own search.
 *
 * The search names only a quantity, so a card must be found while the library has one
 * (CR 701.23d) — `chooseExactly(1)`, as Praetor's Grasp.
 */
val BitterOrdeal = card("Bitter Ordeal") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Search target player's library for a card and exile it. Then that player shuffles.\n" +
        "Gravestorm (When you cast this spell, copy it for each permanent put into a graveyard this turn. " +
        "You may choose new targets for the copies.)"

    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.CopyTargetSpell(
            target = EffectTarget.TriggeringEntity,
            copies = DynamicAmounts.permanentsPutIntoGraveyardFromBattlefieldThisTurn(),
        )
        description = "Gravestorm — copy this spell for each permanent put into a graveyard this turn. " +
            "You may choose new targets for the copies."
    }

    spell {
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            val library = gather(CardSource.FromZone(Zone.LIBRARY, player.asPlayer), search = true)
            val found = chooseExactly(1, from = library, prompt = "Search that player's library for a card to exile")
            exile(found, player.asPlayer)
            run(Effects.ShuffleLibrary(player))
            run(EmitLibrarySearchedEventEffect)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "80"
        artist = "Daarken"
        imageUri = "https://cards.scryfall.io/normal/front/2/8/2879e7a1-0256-4116-be22-7c9972e4ce0b.jpg?1783943112"
    }
}
