package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Shield of the Righteous
 * {W}{U}
 * Artifact — Equipment
 * Equipped creature gets +0/+2 and has vigilance.
 * Whenever equipped creature blocks a creature, that creature doesn't untap during its
 * controller's next untap step.
 * Equip {2}
 *
 * `Triggers.attached.blocks(attackerFilter = Creature)` fans out once per creature the equipped
 * creature blocks, with that attacker as the triggering entity. The rider doesn't tap it (rulings)
 * and tracks whoever controls it at the next untap step.
 */
val ShieldOfTheRighteous = card("Shield of the Righteous") {
    manaCost = "{W}{U}"
    colorIdentity = "WU"
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +0/+2 and has vigilance.\n" +
        "Whenever equipped creature blocks a creature, that creature doesn't untap during its controller's next untap step.\n" +
        "Equip {2}"

    staticAbility {
        ability = ModifyStats(0, 2)
    }
    staticAbility {
        ability = GrantKeyword(Keyword.VIGILANCE)
    }
    triggeredAbility {
        trigger = Triggers.attached.blocks(attackerFilter = GameObjectFilter.Creature)
        effect = Effects.GrantKeyword(
            AbilityFlag.DOESNT_UNTAP,
            EffectTarget.TriggeringEntity,
            Duration.UntilAfterAffectedControllersNextUntap(),
        )
    }
    equipAbility("{2}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "11"
        artist = "David Palumbo"
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9e6474b6-1e1a-4c29-8f01-1cabf729b34f.jpg?1783942441"
        ruling("2009-05-01", "When the equipped creature blocks a creature, Shield of the Righteous's second ability doesn't tap the blocked creature (in case it happens to be untapped due to vigilance, for example). It just causes that creature to not untap during its controller's next untap step.")
        ruling("2009-05-01", "If the blocked creature is already untapped at the time its controller's next untap step begins, this ability has no effect. It won't apply at some later time when that creature is tapped.")
        ruling("2009-05-01", "Shield of the Righteous's second ability doesn't track the blocked creature's controller. If that creature changes controllers before its old controller's next untap step, this ability will prevent it from untapping during its new controller's next untap step.")
    }
}
