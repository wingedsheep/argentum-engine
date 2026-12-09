package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Cruel Ultimatum — Shards of Alara #164 (canonical printing)
 * {U}{U}{B}{B}{B}{R}{R} · Sorcery
 *
 * Target opponent sacrifices a creature of their choice, discards three cards, then loses 5 life.
 * You return a creature card from your graveyard to your hand, draw three cards, then gain 5 life.
 *
 * The only target is the opponent. Every action runs in printed order, so the creature card to
 * return is chosen on resolution, after the sacrifice — a creature the opponent controlled but you
 * own is a legal pick (Sudden Reclamation's untargeted `chooseExactly(1)` shape; an empty pool skips
 * the choice and the rest still happens).
 */
val CruelUltimatum = card("Cruel Ultimatum") {
    manaCost = "{U}{U}{B}{B}{B}{R}{R}"
    colorIdentity = "UBR"
    typeLine = "Sorcery"
    oracleText = "Target opponent sacrifices a creature of their choice, discards three cards, then loses 5 life. " +
        "You return a creature card from your graveyard to your hand, draw three cards, then gain 5 life."

    spell {
        val opponent = target(Targets.Opponent)
        effect = Effects.Sacrifice(GameObjectFilter.Creature, 1, opponent) then
            Patterns.Hand.discardCards(3, opponent) then
            Effects.LoseLife(5, opponent) then
            Effects.Pipeline {
                val graveyard = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You))
                val creature = chooseExactly(
                    1,
                    from = graveyard,
                    filter = GameObjectFilter.Creature,
                    prompt = "Choose a creature card to return to your hand",
                    selectedLabel = "Return to hand",
                )
                toHand(creature)
            } then
            Effects.DrawCards(3) then
            Effects.GainLife(5)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "164"
        artist = "Ralph Horsley"
        flavorText = "There is always a greater power."
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0d267804-23de-4521-ae64-4dd5cd836c6c.jpg?1783942546"
        ruling(
            "2017-03-14",
            "Cruel Ultimatum's only target is an opponent. You don't choose which creature card in your " +
                "graveyard you'll return to your hand until Cruel Ultimatum resolves."
        )
        ruling(
            "2017-03-14",
            "All of the actions for Cruel Ultimatum are performed sequentially, in the order listed. Earlier " +
                "actions may affect how you perform later actions. For example, if the opponent sacrifices a " +
                "creature that they control but you own, it will end up in your graveyard. When Cruel Ultimatum " +
                "lets you return a creature card from your graveyard to your hand, you can choose that one."
        )
    }
}
