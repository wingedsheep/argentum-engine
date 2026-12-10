package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.scripting.AsThoughDamageRecipients
import com.wingedsheep.sdk.scripting.DamageAsThoughSourceHad
import com.wingedsheep.sdk.scripting.GrantCantLoseGameFromLife

/**
 * Phyrexian Unlife
 * {2}{W}
 * Enchantment
 *
 * You don't lose the game for having 0 or less life.
 * As long as you have 0 or less life, all damage is dealt to you as though its source had infect.
 *
 * The gate is read when damage is dealt, so damage that takes you from positive life to 0 or less
 * is ordinary life loss; only the damage after that turns into poison counters.
 */
val PhyrexianUnlife = card("Phyrexian Unlife") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "You don't lose the game for having 0 or less life.\n" +
        "As long as you have 0 or less life, all damage is dealt to you as though its source had infect. " +
        "(Damage is dealt to you in the form of poison counters.)"

    staticAbility { ability = GrantCantLoseGameFromLife }
    staticAbility {
        ability = ConditionalStaticAbility(
            ability = DamageAsThoughSourceHad(Keyword.INFECT, AsThoughDamageRecipients.YOU),
            condition = Conditions.LifeAtMost(0)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Jason Chan"
        imageUri = "https://cards.scryfall.io/normal/front/b/4/b4a1e16a-39f0-47ab-aba8-73e82ba9ab18.jpg?1783941325"
    }
}
