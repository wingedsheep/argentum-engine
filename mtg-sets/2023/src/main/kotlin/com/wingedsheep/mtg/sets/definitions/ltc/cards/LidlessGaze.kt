package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.LookAudience
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.references.Player

val LidlessGaze = card("Lidless Gaze") {
    manaCost = "{2}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Sorcery"
    oracleText = "Exile the top card of each player's library. Until the end of your next turn, you may play those " +
        "cards, and mana of any type can be spent to cast those spells.\n" +
        "Flashback {2}{B}{R} (You may cast this card from your graveyard for its flashback cost. Then " +
        "exile it.)"

    spell {
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(1, Player.Each), lookAudience = LookAudience.None)
            exile(cards)
            run(Effects.GrantMayPlayFromExile(cards, MayPlayExpiry.UntilEndOfNextTurn, withAnyManaType = true))
        }
    }

    keywordAbility(KeywordAbility.flashback("{2}{B}{R}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "59"
        artist = "Yigit Koroglu"
        imageUri = "https://cards.scryfall.io/normal/front/6/9/6937954b-353a-47ac-a0c0-f731fe3881a6.jpg?1783916018"
        ruling("2023-06-16", "Snow mana is not a type of mana. Lidless Gaze won't let you pay a snow cost using mana produced by a nonsnow source.")
        ruling("2023-06-16", "Lidless Gaze uses a new template indicating that you may spend mana as though it were mana of any type to cast the exiled cards. The six types of mana are white, blue, black, red, green, and colorless.")
    }
}
