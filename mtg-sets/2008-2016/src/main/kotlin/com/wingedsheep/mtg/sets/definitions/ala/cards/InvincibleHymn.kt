package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Invincible Hymn
 * {6}{W}{W}
 * Sorcery
 * Count the number of cards in your library. Your life total becomes that number.
 *
 * The library is counted once, on resolution; setting the life total gains or loses the
 * difference, so life-gain/life-loss interactions apply.
 */
val InvincibleHymn = card("Invincible Hymn") {
    manaCost = "{6}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Count the number of cards in your library. Your life total becomes that number."

    spell {
        effect = Effects.SetLifeTotal(DynamicAmounts.count(Player.You, Zone.LIBRARY))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Matt Stewart"
        flavorText = "Bantians believe those who are born into the highest caste and live a life of discipline and virtue can ascend to become angels."
        imageUri = "https://cards.scryfall.io/normal/front/7/1/712c64bc-ba0c-4bab-9329-54805f4efa8a.jpg?1783942581"
        ruling(
            "2008-10-01",
            "Invincible Hymn checks the number of cards in your library just once: when it resolves. It doesn't continuously modify your life total as your library size changes."
        )
        ruling(
            "2008-10-01",
            "For your life total to become the appropriate number, you actually gain or lose the necessary amount of life. For example, if your life total is 20 and your library has thirty-two cards in it when Invincible Hymn resolves, Invincible Hymn will cause you to gain 12 life. Other cards that interact with life gain or life loss will interact with Invincible Hymn accordingly."
        )
    }
}
