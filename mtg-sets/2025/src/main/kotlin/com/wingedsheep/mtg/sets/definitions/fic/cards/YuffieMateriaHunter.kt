package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.ninjutsu
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val YuffieMateriaHunter = card("Yuffie, Materia Hunter") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Ninja"
    power = 3
    toughness = 3
    oracleText = "Ninjutsu {1}{R} ({1}{R}, Return an unblocked attacker you control to hand: Put this card onto the " +
        "battlefield from your hand tapped and attacking.)\n" +
        "When Yuffie enters, gain control of target noncreature artifact for as long as you control " +
        "Yuffie. Then you may attach an Equipment you control to Yuffie."

    ninjutsu("{1}{R}")

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter(GameObjectFilter.Artifact.notCreature()))
        effect = Effects.GainControl(t, Duration.WhileYouControlSource()) then
            Effects.Pipeline {
            val equipment = chooseUpTo(
                1, gather(GameObjectFilter.Artifact.youControl().withSubtype("Equipment").couldAttachTo(EffectTarget.Self)),
                prompt = "Attach an Equipment to Yuffie", useTargetingUI = true
            )
            ifNotEmpty(equipment) {
                run(Effects.AttachTargetEquipmentToCreature(equipment.asTarget, EffectTarget.Self))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "65"
        artist = "Touge369"
        imageUri = "https://cards.scryfall.io/normal/front/1/1/117bb5db-4a1c-4704-b0b5-c67b45ac2f52.jpg?1783906353"
        ruling("2025-06-06", "If the target of Yuffie's last ability is illegal as the ability tries to resolve, it won't resolve and none of its effects will happen. You won't attach any Equipment to Yuffie.")
        ruling("2025-06-06", "The ninjutsu ability can be activated only after blockers have been declared. Before then, attacking creatures are neither blocked nor unblocked.")
        ruling("2025-06-06", "The ninjutsu ability can be activated during the declare blockers step, combat damage step, or end of combat step. If you wait until after the declare blockers step, because all combat damage is dealt at once, Yuffie won't normally deal combat damage.")
        ruling("2025-06-06", "As you activate Yuffie's ninjutsu ability, you reveal Yuffie from your hand and return the attacking creature. Yuffie isn't put onto the battlefield until the ability resolves. If Yuffie leaves your hand before then, it won't enter at all.")
        ruling("2025-06-06", "You can't use Yuffie's last ability to try to attach an Equipment to Yuffie if that Equipment can't legally be attached to Yuffie.")
        ruling("2025-06-06", "If you lose control of Yuffie or it leaves the battlefield before its last ability resolves, you won't gain control of the target noncreature artifact.")
        ruling("2025-06-06", "Yuffie enters attacking the same player, planeswalker, or battle the returned creature was attacking. This is a rule specific to ninjutsu; in other cases, when a creature is put onto the battlefield attacking, that creature's controller chooses which player, planeswalker, or battle it's attacking.")
        ruling("2025-06-06", "If at least one creature in combat has first strike or double strike, you can activate Yuffie's ninjutsu ability during the first-strike combat damage step. In that case, Yuffie will deal combat damage during the regular combat damage step, even if it has first strike.")
        ruling("2025-06-06", "Although Yuffie enters attacking when its ninjutsu ability resolves, it was never declared as an attacking creature (for purposes of abilities that trigger whenever a creature attacks, for example).")
    }
}
