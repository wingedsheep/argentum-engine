package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.AfterResolveDestination
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val StormOfMemories = card("Storm of Memories") {
    manaCost = "{2}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Storm (When you cast this spell, copy it for each spell cast before it this turn.)\n" +
        "Exile an instant or sorcery card with mana value 3 or less from your graveyard at random. You may " +
        "cast it without paying its mana cost. If that spell would be put into a graveyard, exile it instead."

    keywords(Keyword.STORM)

    spell {
        effect = Effects.Pipeline {
            val cards = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You,
                GameObjectFilter.InstantOrSorcery.manaValueAtMost(3)))
            val exiled = moveTracked(chooseRandom(1, cards), CardDestination.ToZone(Zone.EXILE))
            val chosen = chooseSpell(exiled, required = false)
            run(Effects.CastFromCollectionWithoutPayingCost(chosen, insteadOfGraveyard = AfterResolveDestination.EXILE))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "126"
        artist = "NIJIMAARC"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/253266de-0eeb-46c7-9912-145586661fc4.jpg?1783904817"
        ruling("2025-10-02", "The copies are put directly onto the stack. They aren't cast and won't be counted by other spells with storm cast later in the turn.")
        ruling("2025-10-02", "The instants or sorceries cast using copies of Storm of Memories go on the stack as each copy of Storm of Memories resolves, and those spells will each resolve before more copies of Storm of Memories resolve.")
        ruling("2025-10-02", "The triggered ability that creates the copies can itself be countered by anything that can counter a triggered ability. If it is countered, no copies will be put onto the stack.")
        ruling("2025-10-02", "A copy of a spell can be countered like any other spell, but it must be countered individually. Countering a spell with storm won't affect the copies.")
        ruling("2025-10-02", "Spells cast from zones other than a player's hand and spells that were countered or otherwise failed to resolve are counted by the storm ability.")
    }
}
