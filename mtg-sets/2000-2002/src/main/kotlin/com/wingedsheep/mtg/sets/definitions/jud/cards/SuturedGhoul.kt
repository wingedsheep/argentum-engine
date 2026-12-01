package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.OnEnterRun
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Sutured Ghoul
 * {4}{B}{B}{B}
 * Creature — Zombie
 * * / *
 * Trample
 * As this creature enters, exile any number of creature cards from your graveyard.
 * Sutured Ghoul's power is equal to the total power of the exiled cards and its toughness is
 * equal to their total toughness.
 *
 * The exile links each card to the Ghoul, and its stats sum the linked pile's power and toughness.
 * An exiled `*` creature counts what its own characteristic-defining ability says in exile
 * (first ruling: a Dungrove Elder grows the Ghoul as its controller's Forests do). Off the
 * battlefield the Ghoul is 0/0 (second ruling) — its linked pile outlives the permanent, so the
 * sum is gated on the Ghoul being on the battlefield. The choice runs after the Ghoul is already
 * on the battlefield, so it can never pick itself (third ruling).
 */
private val onBattlefield = Conditions.SourceInZone(Zone.BATTLEFIELD)
private val exiledCreatures = DynamicAmounts.zone(Player.Each, Zone.EXILE, GameObjectFilter.Creature.exiledWithSource())

val SuturedGhoul = card("Sutured Ghoul") {
    manaCost = "{4}{B}{B}{B}"
    typeLine = "Creature — Zombie"
    oracleText = "Trample\n" +
        "As this creature enters, exile any number of creature cards from your graveyard.\n" +
        "Sutured Ghoul's power is equal to the total power of the exiled cards and its toughness " +
        "is equal to their total toughness."

    dynamicPower(DynamicAmounts.conditional(onBattlefield, exiledCreatures.sumPower(), DynamicAmounts.fixed(0)))
    dynamicToughness(DynamicAmounts.conditional(onBattlefield, exiledCreatures.sumToughness(), DynamicAmounts.fixed(0)))

    keywords(Keyword.TRAMPLE)

    replacementEffect(
        OnEnterRun(
            Effects.Pipeline {
                val ghoulCandidates = gather(
                    CardSource.FromZone(
                        zone = Zone.GRAVEYARD,
                        player = Player.You,
                        filter = GameObjectFilter.Creature,
                    )
                )
                val ghoulExiled = chooseAnyNumber(
                    from = ghoulCandidates,
                    prompt = "Choose any number of creature cards to exile with Sutured Ghoul",
                    selectedLabel = "Exile",
                )
                exile(ghoulExiled, linkToSource = true)
            }
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "73"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f769536f-def1-40b8-863f-ba12c7cb0d87.jpg?1783945121"
    }
}
