package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect

/**
 * Earwig Squad
 * {3}{B}{B}
 * Creature — Goblin Rogue
 * 5/3
 * Prowl {2}{B} (You may cast this for its prowl cost if you dealt combat damage to a player this turn with a Goblin or Rogue.)
 * When this creature enters, if its prowl cost was paid, search target opponent's library for three
 * cards and exile them. Then that player shuffles.
 *
 * The enters trigger's intervening "if" reads [Conditions.ProwlCostWasPaid]. The search names only a
 * quantity, so three cards must be found while the library holds that many (CR 701.23d); a smaller
 * library gives up all it has. The cards are exiled face up (ruling).
 */
val EarwigSquad = card("Earwig Squad") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Goblin Rogue"
    power = 5
    toughness = 3
    oracleText = "Prowl {2}{B} (You may cast this for its prowl cost if you dealt combat damage to a player this turn with a Goblin or Rogue.)\n" +
        "When this creature enters, if its prowl cost was paid, search target opponent's library for three " +
        "cards and exile them. Then that player shuffles."

    keywordAbility(KeywordAbility.prowl("{2}{B}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.ProwlCostWasPaid
        val opponent = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val library = gather(CardSource.FromZone(Zone.LIBRARY, opponent.asPlayer), search = true)
            val found = chooseExactly(
                3,
                from = library,
                prompt = "Search your opponent's library for three cards to exile",
                selectedLabel = "Exile"
            )
            exile(found, opponent.asPlayer)
            run(Effects.ShuffleLibrary(opponent))
            run(EmitLibrarySearchedEventEffect)
        }
        description = "When this creature enters, if its prowl cost was paid, search target opponent's " +
            "library for three cards and exile them. Then that player shuffles."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "60"
        artist = "Warren Mahy"
        imageUri = "https://cards.scryfall.io/normal/front/0/1/0116416b-ed95-4fa2-abc5-446de5c3106b.jpg?1783942794"
        ruling("2013-06-07", "The cards are exiled face up. All players will know what they are.")
    }
}
