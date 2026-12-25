package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AbilityTriggerCause
import com.wingedsheep.sdk.scripting.AdditionalSourceTriggers
import com.wingedsheep.sdk.scripting.GameObjectFilter

val PanopticProjektor = card("Panoptic Projektor") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: The next face-down creature spell you cast this turn costs {3} less to cast.\n" +
        "If turning a face-down permanent face up causes a triggered ability of a permanent you control to " +
        "trigger, that ability triggers an additional time."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.ReduceNextSpellCost(DynamicAmounts.fixed(3), GameObjectFilter.Creature.faceDown())
    }

    staticAbility {
        ability = AdditionalSourceTriggers(
            sourceFilter = GameObjectFilter.Permanent,
            excludeSelf = false,
            cause = AbilityTriggerCause.TURNED_FACE_UP,
            description = "If turning a permanent face up causes an ability of a permanent you control to trigger, it triggers an additional time.",
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "44"
        artist = "Alfven Ato"
        flavorText = "It displays every fact, every suspect, and every scrap of evidence for every case the Agency oversees."
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b0912773-42ae-4149-aaa5-194856a1055a.jpg?1783913038"
        ruling("2024-02-02", "Panoptic Projektor’s last ability affects a permanent’s own abilities that trigger when it turns face up as well as other triggered abilities that trigger when that permanent turns face up. Such triggered abilities start with “when” or “whenever”.")
        ruling("2024-02-02", "Panoptic Projektor’s last ability doesn’t copy the triggered ability; it just causes the ability to trigger twice. Any choices made as you put the ability onto the stack, such as modes and targets, are made separately for each instance of the ability. Any choices made on resolution, such as whether to put counters on a permanent, are also made individually.")
        ruling("2024-02-02", "If you control two copies of Panoptic Projektor, a face-down permanent turning face up causes abilities to trigger three times, not four. A third Panoptic Projektor causes abilities to trigger four times, a fourth causes abilities to trigger five times, and so on.")
        ruling("2024-02-02", "Replacement effects are unaffected by Panoptic Projektor’s last ability. For example, abilities that apply “as [this permanent] is turned face up,” such as that of Crowd-Control Warden, are unaffected.")
    }
}
