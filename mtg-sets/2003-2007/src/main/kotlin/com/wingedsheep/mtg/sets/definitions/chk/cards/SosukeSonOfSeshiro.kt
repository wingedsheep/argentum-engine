package com.wingedsheep.mtg.sets.definitions.chk.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Sosuke, Son of Seshiro
 * {2}{G}{G}
 * Legendary Creature — Snake Warrior
 * 3/4
 *
 * Other Snake creatures you control get +1/+0.
 * Whenever a Warrior you control deals combat damage to a creature, destroy that creature at end of
 * combat.
 *
 * The lord line prints "Snake **creatures**", so it filters on [GameObjectFilter.Creature] with
 * `excludeSelf` for the printed "Other"; the trigger's bare "a Warrior you control" is any permanent
 * with the subtype, hence [GameObjectFilter.Permanent] there.
 *
 * The trigger is Sosuke's own, watching each Warrior you control. The deathtouch-at-a-delay is a
 * delayed trigger at [Step.END_COMBAT] destroying [EffectTarget.DamageRecipient], the creature that
 * was dealt the damage, rather than an immediate destroy, so a creature that leaves
 * combat or gains indestructible in the meantime behaves correctly.
 */
val SosukeSonOfSeshiro = card("Sosuke, Son of Seshiro") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Snake Warrior"
    power = 3
    toughness = 4
    oracleText = "Other Snake creatures you control get +1/+0.\n" +
        "Whenever a Warrior you control deals combat damage to a creature, destroy that creature " +
        "at end of combat."

    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 0,
            filter = GroupFilter(
                GameObjectFilter.Creature.withSubtype(Subtype.SNAKE).youControl(),
                excludeSelf = true
            )
        )
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype(Subtype.WARRIOR).youControl())
            .dealsCombatDamage(Recipient.AnyCreature)
        effect = Effects.CreateDelayedTrigger(
            step = Step.END_COMBAT,
            effect = Effects.Destroy(EffectTarget.DamageRecipient)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "244"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d1aa2451-e4f0-423b-826e-ae1f93b99e07.jpg?1783944282"
    }
}
