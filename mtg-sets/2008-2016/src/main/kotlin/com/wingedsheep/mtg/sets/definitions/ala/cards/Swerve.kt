package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Swerve — Shards of Alara #200 (canonical printing)
 * {U}{R} · Instant
 *
 * Change the target of target spell with a single target.
 *
 * Misdirection's spell shape: "with a single target" is the targeting restriction
 * `withSingleTarget()`, and [Effects.ChangeTarget] asks for the new target on resolution from the
 * spell's own requirement — leaving it unchanged when there is no other legal target (ruling).
 */
val Swerve = card("Swerve") {
    manaCost = "{U}{R}"
    colorIdentity = "UR"
    typeLine = "Instant"
    oracleText = "Change the target of target spell with a single target."

    spell {
        target(TargetFilter.SpellOnStack.withSingleTarget())
        effect = Effects.ChangeTarget()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "200"
        artist = "Karl Kopinski"
        flavorText = "\"We can't beat the necromancers in numbers or raw power. We must beat them with " +
            "ingenuity and timing.\"\n—Rannon, Vithian holdout"
        imageUri = "https://cards.scryfall.io/normal/front/1/0/10affb59-7c57-4b72-892b-d813f385f4a9.jpg?1783942538"
        ruling("2010-03-01", "An Aura spell on the stack targets the object or player which it will enchant upon entering. Thus, an Aura spell is a \"spell with a single target\", which means you may use Swerve to change that target. Doing so will cause it to enter enchanting the new target rather than the original one.")
        ruling("2008-10-01", "Swerve targets only the spell whose target will be changed. It doesn't directly affect the original target of that spell or the new target of that spell.")
        ruling("2008-10-01", "You don't choose the new target for the spell until Swerve resolves. You must change the target if possible. However, you can't change the target to an illegal target. If there are no legal targets, the target isn't changed. It doesn't matter if the original target of that spell has somehow become illegal.")
        ruling("2008-10-01", "If you cast Swerve on a spell that targets a spell on the stack (like Cancel does, for example), you can't change that spell's target to itself. You can, however, change that spell's target to Swerve. If you do, that spell won't resolve when it tries to resolve because Swerve will have left the stack by then.")
        ruling("2008-10-01", "If a spell targets multiple things, you can't target it with Swerve, even if all but one of those targets has become illegal.")
        ruling("2008-10-01", "If a spell targets the same player or object multiple times, you can't target it with Swerve.")
    }
}
