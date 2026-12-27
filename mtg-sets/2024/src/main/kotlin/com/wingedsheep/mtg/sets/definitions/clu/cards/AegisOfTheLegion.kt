package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mentorTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AegisOfTheLegion = card("Aegis of the Legion") {
    manaCost = "{R}{W}"
    colorIdentity = "RW"
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +1/+1 and has mentor. (Whenever it attacks, put a +1/+1 counter on target attacking creature with lesser power.)\n" +
        "Whenever equipped creature mentors a creature, put a shield counter on that creature. (If that creature would be dealt damage or destroyed, remove a shield counter from it instead.)\n" +
        "Equip {3}"

    staticAbility {
        ability = ModifyStats(1, 1, Filters.EquippedCreature)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.MENTOR, Filters.EquippedCreature)
    }

    staticAbility {
        ability = GrantTriggeredAbility(mentorTriggeredAbility(), Filters.EquippedCreature)
    }

    triggeredAbility {
        trigger = Triggers.attached.mentors()
        effect = Effects.AddCounters(CounterType.SHIELD, 1, EffectTarget.TriggeringEntity)
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Alexandre Honoré"
        imageUri = "https://cards.scryfall.io/normal/front/7/6/76cd4e45-30a0-4a24-9612-adeb8fddff23.jpg?1783912578"
        ruling("2024-02-02", "If the creature with mentor leaves the battlefield with the mentor ability on the stack, use its power as that creature last existed on the battlefield to determine whether the target creature has lesser power.")
        ruling("2024-02-02", "Mentor compares the power of the creature with mentor with that of the target creature at two different times: once as the triggered ability is put onto the stack, and once as the triggered ability resolves. If you wish to raise a creature's power so its mentor ability can target a bigger creature, the last chance you have to do so is during the beginning of combat step.")
        ruling("2024-02-02", "Aegis of the Legion's last ability triggers when a mentor ability of the equipped creature resolves. If it became unattached from a creature before a mentor ability of that creature resolves, Aegis of the Legion's last ability won't trigger when that ability resolves. Similarly, if Aegis of the Legion becomes attached to a creature that is the source of a mentor ability on the stack, Aegis of the Legion's last ability will trigger when that mentor ability resolves.")
        ruling("2024-02-02", "If the target creature's power is no longer less than the attacking creature's power as the ability resolves, mentor doesn't add a +1/+1 counter. For example, if two 3/3 creatures with mentor attack and both mentor triggers target the same 2/2 creature, the first to resolve puts a +1/+1 counter on it and the second does nothing.")
    }
}
