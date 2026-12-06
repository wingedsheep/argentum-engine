package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Tuktuk Scrapper
 * {3}{R}
 * Creature — Goblin Artificer Ally
 * 2/2
 *
 * Whenever this creature or another Ally you control enters, you may destroy target artifact. If
 * that artifact is put into a graveyard this way, this creature deals damage to that artifact's
 * controller equal to the number of Allies you control.
 *
 * Werewolf Ransacker's destroy-then-check pipeline: the controller is snapshotted before the
 * destroy, and only an artifact that actually reached a graveyard (not indestructible, not
 * regenerated, not replaced elsewhere — 2013-07-01 ruling) yields the damage. The Ally count is
 * stored after the destroy and *before* `forEachCaptured`, because inside that loop `Player.You`
 * is rebound to the artifact's controller; "Allies you control" means the trigger's controller.
 */
val TuktukScrapper = card("Tuktuk Scrapper") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Artificer Ally"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature or another Ally you control enters, you may destroy target artifact. " +
        "If that artifact is put into a graveyard this way, this creature deals damage to that artifact's " +
        "controller equal to the number of Allies you control."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Ally").youControl()).enters()
        optional = true
        target(TargetFilter.Artifact)
        effect = Effects.Pipeline {
            val targets = gather(CardSource.ChosenTargets)
            val controllers = captureControllers(targets)
            val moved = moveTracked(targets, CardDestination.ToZone(Zone.GRAVEYARD), moveType = MoveType.Destroy)
            val inGraveyard = filter(
                moved,
                GameObjectFilter.Any.withStatePredicate(StatePredicate.InZone(Zone.GRAVEYARD)),
            )
            val allies = storeNumber(
                DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Ally")).count(),
                name = "allies",
            )
            forEachCaptured(inGraveyard, original = targets, controllers = controllers) {
                run(Effects.DealDamage(allies.amount, EffectTarget.Controller))
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "94"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d3a84a2a-6384-497a-8ee2-de0fa74fcc80.jpg?1783942047"
        ruling(
            "2013-07-01",
            "If the targeted artifact has indestructible or regenerates (or you choose not to destroy it), " +
                "Tuktuk Scrapper doesn't deal damage to that artifact's controller. Similarly, if the targeted " +
                "artifact is destroyed but a replacement effect moves it to a different zone instead of its owner's " +
                "graveyard, Tuktuk Scrapper doesn't deal damage to that artifact's controller.",
        )
        ruling(
            "2010-03-01",
            "A token permanent that's destroyed is put into its owner's graveyard before it ceases to exist. " +
                "If a token is destroyed by Tuktuk Scrapper's ability, Tuktuk Scrapper deals damage to that token's controller.",
        )
    }
}
