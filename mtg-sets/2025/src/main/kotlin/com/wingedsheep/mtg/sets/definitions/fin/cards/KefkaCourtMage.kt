package com.wingedsheep.mtg.sets.definitions.fin.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Kefka, Court Mage // Kefka, Ruler of Ruin
 * {2}{U}{B}{R} — Legendary Creature — Human Wizard 4/5
 *   // Legendary Creature — Avatar Wizard 5/7
 *
 * Front — Kefka, Court Mage:
 *   Whenever Kefka enters or attacks, each player discards a card. Then you draw a card for each
 *   card type among cards discarded this way.
 *   {8}: Each opponent sacrifices a permanent of their choice. Transform Kefka. Activate only as
 *   a sorcery.
 *
 * Back — Kefka, Ruler of Ruin:
 *   Flying
 *   Whenever an opponent loses life during your turn, you draw that many cards.
 *
 * Modeling notes:
 *  - "enters or attacks" has no combined trigger in the engine — it is two sibling triggered
 *    abilities sharing one body (the Sephiroth / Gilgamesh shape).
 *  - The {8} ability is a mana-only, sorcery-speed activated ability. Each opponent sacrifices a
 *    permanent of *their* choice (edict — the sacrificing player chooses). Transform targets Self,
 *    so a dead Kefka simply doesn't transform.
 *  - Back "an opponent loses life during your turn" = `Triggers.anOpponent.losesLife()` gated by
 *    `triggerRestriction = Conditions.IsYourTurn` (fire-time only), drawing life-lost-many cards.
 */
private val KefkaRulerOfRuin = card("Kefka, Ruler of Ruin") {
    manaCost = ""
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Avatar Wizard"
    oracleText = "Flying\n" +
        "Whenever an opponent loses life during your turn, you draw that many cards."
    power = 5
    toughness = 7

    keywords(Keyword.FLYING)

    // Whenever an opponent loses life during your turn, you draw that many cards.
    triggeredAbility {
        trigger = Triggers.anOpponent.losesLife()
        triggerRestriction = Conditions.IsYourTurn
        effect = Effects.DrawCards(
            DynamicAmounts.triggerLifeLost()
        )
        description = "Whenever an opponent loses life during your turn, you draw that many cards."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "231"
        artist = "Xui Ton"
        imageUri = "https://cards.scryfall.io/normal/back/8/f/8fcf3fbb-1ddd-437e-81c1-f5a3133f5ee8.jpg?1782686419"
    }
}

private val KefkaCourtMageFrontFace = card("Kefka, Court Mage") {
    manaCost = "{2}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Human Wizard"
    oracleText = "Whenever Kefka enters or attacks, each player discards a card. Then you draw a " +
        "card for each card type among cards discarded this way.\n" +
        "{8}: Each opponent sacrifices a permanent of their choice. Transform Kefka. Activate " +
        "only as a sorcery."
    power = 4
    toughness = 5

    val discardAndDraw = Effects.Pipeline {
        val discarded = discardTogether(Player.ActivePlayerFirst)
        run(Effects.DrawCards(DynamicAmounts.distinctCardTypesIn(discarded)))
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = discardAndDraw
        description = "Whenever Kefka enters, each player discards a card. Then you draw a card " +
            "for each card type among cards discarded this way."
    }
    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = discardAndDraw
        description = "Whenever Kefka attacks, each player discards a card. Then you draw a card " +
            "for each card type among cards discarded this way."
    }

    // {8}: Each opponent sacrifices a permanent of their choice. Transform Kefka. Sorcery speed.
    activatedAbility {
        cost = Costs.Mana("{8}")
        timing = TimingRule.SorcerySpeed
        effect = Effects.Sacrifice(
            GameObjectFilter.Any,
            1,
            EffectTarget.PlayerRef(Player.EachOpponent)
        ) then
            Effects.Transform(EffectTarget.Self)
        description = "{8}: Each opponent sacrifices a permanent of their choice. Transform " +
            "Kefka. Activate only as a sorcery."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "231"
        artist = "Xui Ton"
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8fcf3fbb-1ddd-437e-81c1-f5a3133f5ee8.jpg?1782686419"
        ruling(
            "2025-06-06",
            "The card types in Magic include artifact, battle, creature, enchantment, instant, " +
                "kindred, land, planeswalker, and sorcery. Legendary, basic, and snow are " +
                "supertypes, not card types; Hero and Saga are subtypes, not card types."
        )
        ruling(
            "2025-06-06",
            "While resolving Kefka, Court Mage's last ability, the next opponent in turn order " +
                "chooses a permanent they control, then each other opponent in turn order does " +
                "the same. Then each of the chosen permanents are sacrificed simultaneously."
        )
    }
}

val KefkaCourtMage: CardDefinition = CardDefinition.doubleFacedCreature(
    frontFace = KefkaCourtMageFrontFace,
    backFace = KefkaRulerOfRuin,
)
