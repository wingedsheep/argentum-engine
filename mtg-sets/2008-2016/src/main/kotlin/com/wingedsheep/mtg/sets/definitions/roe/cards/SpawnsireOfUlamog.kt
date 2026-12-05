package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Spawnsire of Ulamog
 * {10}
 * Creature — Eldrazi
 * 7/11
 *
 * Annihilator 1
 * {4}: Create two 0/1 colorless Eldrazi Spawn creature tokens. They have "Sacrifice this token:
 * Add {C}."
 * {20}: Cast any number of Eldrazi spells from among cards you own outside the game without paying
 * their mana costs.
 *
 * "Outside the game" is the owner's sideboard (CR 400.11a; the sanctioned-play ruling). The casts
 * happen during the ability's resolution, one after another, ignoring type-based timing — the
 * free-cast loop over the gathered sideboard cards.
 */
val SpawnsireOfUlamog = card("Spawnsire of Ulamog") {
    manaCost = "{10}"
    colorIdentity = ""
    typeLine = "Creature — Eldrazi"
    power = 7
    toughness = 11
    oracleText = "Annihilator 1 (Whenever this creature attacks, defending player sacrifices a " +
        "permanent of their choice.)\n" +
        "{4}: Create two 0/1 colorless Eldrazi Spawn creature tokens. They have \"Sacrifice this " +
        "token: Add {C}.\"\n" +
        "{20}: Cast any number of Eldrazi spells from among cards you own outside the game " +
        "without paying their mana costs."

    keywordAbility(KeywordAbility.annihilator(1))

    // Annihilator 1 — the lowering of the display-only keyword ability above.
    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Sacrifice(
            GameObjectFilter.Permanent,
            1,
            EffectTarget.PlayerRef(Player.DefendingPlayer)
        )
        description = "Annihilator 1"
    }

    activatedAbility {
        cost = Costs.Mana("{4}")
        effect = Effects.CreateEldraziSpawn(2)
    }

    activatedAbility {
        cost = Costs.Mana("{20}")
        effect = Effects.Pipeline {
            val outside = gather(
                CardSource.FromZone(Zone.SIDEBOARD, Player.You, GameObjectFilter.Any.withSubtype("Eldrazi"))
            )
            run(Effects.CastAnyNumberFromCollectionWithoutPayingCost(outside))
        }
        description = "Cast any number of Eldrazi spells from among cards you own outside the game " +
            "without paying their mana costs."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Izzy"
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9ff46819-bfb3-4448-ab4f-f22ff9e2b2b4.jpg?1783942012"

        ruling(
            "2010-06-15",
            "You cast Eldrazi cards from outside the game as part of the resolution of Spawnsire of " +
                "Ulamog's last ability. You may cast those cards in any order. Timing restrictions based " +
                "on the card's type (such as creature or sorcery) are ignored. Other restrictions are not " +
                "(such as the one from Rule of Law). You cast all of the cards you like, putting them onto " +
                "the stack, then the ability finishes resolving. The spells you cast this way will then " +
                "resolve as normal, one at a time, in the opposite order that they were put on the stack. " +
                "They'll remain in the game for the remainder of that game."
        )
        ruling(
            "2010-06-15",
            "If you cast a card \"without paying its mana cost,\" you can't pay any alternative costs. " +
                "On the other hand, if the card has additional costs, you may pay those."
        )
        ruling(
            "2010-06-15",
            "In a casual game, the cards you cast from outside the game come from your personal " +
                "collection. In a sanctioned event, those cards must come from your sideboard. Note that " +
                "you can't cast cards from exile this way; exile is a zone in the game."
        )
    }
}
