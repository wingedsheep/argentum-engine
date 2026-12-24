package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantCantBeCountered
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate

val TaigamOjutaiMaster = card("Taigam, Ojutai Master") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Human Monk"
    power = 3
    toughness = 4
    oracleText = "Instant, sorcery, and Dragon spells you control can't be countered.\n" +
        "Whenever you cast an instant or sorcery spell from your hand, if Taigam attacked this turn, that " +
        "spell gains rebound. (Exile the spell as it resolves. At the beginning of your next upkeep, you " +
        "may cast that card from exile without paying its mana cost.)"

    staticAbility {
        ability = GrantCantBeCountered(
            filter = (GameObjectFilter.InstantOrSorcery or GameObjectFilter.Any.withSubtype(Subtype.DRAGON)).youControl(),
        )
    }

    triggeredAbility {
        trigger = Triggers.you.casts(
            GameObjectFilter.InstantOrSorcery,
            requires = setOf(SpellCastPredicate.CastFromZone(Zone.HAND)),
        )
        interveningIf = Conditions.SourceAttackedThisTurn
        effect = Effects.GrantKeywordToSpell(Keyword.REBOUND)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "46"
        artist = "Simon Dominic"
        imageUri = "https://cards.scryfall.io/normal/front/b/4/b47e2781-544f-442c-98d0-43b9d91bab03.jpg?1783935935"
        ruling("2017-08-25", "At the beginning of your upkeep, all delayed triggered abilities created by rebound effects trigger. You may handle them in any order. A spell you cast this way resolves before you can cast the next one, so one rebounded spell can't target another. Timing permissions based on the card's type (if it's a sorcery) are ignored. Other restrictions, such as \"Cast [this spell] only during combat,\" must be followed.")
        ruling("2017-08-25", "Casting the card again due to rebound's delayed triggered ability is optional. If you choose not to cast the card, or if you can't (perhaps because there are no legal targets available), the card will stay exiled. You won't get another chance to cast it on a future turn.")
        ruling("2017-08-25", "If a spell with rebound that you cast from your hand doesn't resolve for any reason (either because another spell or ability counters it or because all its targets are illegal as it tries to resolve), none of its effects will happen, including rebound. The spell will be put into its owner's graveyard and you won't get to cast it again on your next turn.")
        ruling("2017-08-25", "If a spell moves itself into another zone as part of its resolution (as Teferi's Protection, All Suns' Dawn, and Beacon of Unrest do), rebound won't get a chance to apply.")
        ruling("2017-08-25", "If a replacement effect (such as the one created by Rest in Peace) would cause a spell with rebound that you cast from your hand to be put somewhere other than into your graveyard as it resolves, you can choose whether to apply the rebound effect or the other effect as the spell resolves.")
        ruling("2017-08-25", "If you cast a card from exile, it will go to its owner's graveyard when it resolves, fails to resolve, or is countered. It won't go back to exile.")
        ruling("2017-08-25", "If Taigam leaves the battlefield after it attacks, its last ability won't trigger whenever you cast an instant or sorcery spell from your hand this turn. If it leaves the battlefield after the spell has gained rebound, that spell will still have rebound. Once the card is exiled, rebound's delayed triggered ability will trigger at the beginning of your next upkeep even if you no longer control Taigam.")
        ruling("2017-08-25", "If Taigam is killed in response to you casting a spell, the ability will still trigger and your spell will gain rebound if Taigam attacked.")
    }
}
