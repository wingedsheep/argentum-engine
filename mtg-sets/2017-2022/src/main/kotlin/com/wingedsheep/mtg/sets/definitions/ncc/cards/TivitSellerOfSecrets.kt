package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.events.Recipient

val TivitSellerOfSecrets = card("Tivit, Seller of Secrets") {
    manaCost = "{3}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Creature — Sphinx Rogue"
    power = 6
    toughness = 6
    oracleText = "Flying, ward {3}\n" +
        "Council's dilemma — Whenever Tivit enters or deals combat damage to a player, starting with you, " +
        "each player votes for evidence or bribery. For each evidence vote, investigate. For each bribery " +
        "vote, create a Treasure token.\n" +
        "While voting, you may vote an additional time. (The votes can be for different choices or for the " +
        "same choice.)"

    keywords(Keyword.FLYING)

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{3}")))

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.dealsCombatDamage(Recipient.AnyPlayer))
        effect = Effects.Pipeline {
            val (evidence, bribery) = vote("evidence", "bribery")
            run(Effects.Investigate(evidence.amount))
            run(Effects.CreateTreasure(bribery.amount))
        }
    }

    flags(AbilityFlag.MAY_VOTE_AGAIN)

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "10"
        artist = "Chris Rahn"
        imageUri = "https://cards.scryfall.io/normal/front/9/2/9235977e-a999-4ed0-83a3-742be87b13bb.jpg?1783923378"
        ruling("2022-04-29", "The ability only affects spells and abilities that use the word “vote.” Other cards that involve choices, such as Archangel of Strife, are unaffected.")
        ruling("2022-04-29", "Abilities that allow players to vote an additional time are cumulative. For example, if you control two permanents with this ability, you can vote up to three times.")
        ruling("2022-04-29", "You make all your votes at the same time. Players who vote after you will know all of your votes when making their own.")
        ruling("2022-04-29", "You must make your initial vote, even if you decline to vote an additional time.")
    }
}
