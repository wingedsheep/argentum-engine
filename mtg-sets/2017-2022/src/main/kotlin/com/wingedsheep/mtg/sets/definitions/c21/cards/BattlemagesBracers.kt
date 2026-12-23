package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BattlemagesBracers = card("Battlemage's Bracers") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature has haste.\n" +
        "Whenever an ability of equipped creature is activated, if it isn't a mana ability, you may pay " +
        "{1}. If you do, copy that ability. You may choose new targets for the copy.\n" +
        "Equip {2}"

    staticAbility {
        ability = GrantKeyword(Keyword.HASTE, GroupFilter.attachedCreature())
    }

    triggeredAbility {
        trigger = Triggers.attached.hasAbilityActivated()
        effect = Effects.MayPay(Effects.PayMana("{1}"), Effects.CopyTargetSpellOrAbility(EffectTarget.TriggeringEntity))
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "48"
        artist = "David Gaillet"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1a14aad2-47f0-4d21-9fcf-5ca171faffaf.jpg?1783927595"
        ruling("2021-04-16", "If the ability has {X} in its activation cost, the copy has the same value of X.")
        ruling("2021-04-16", "If the ability is modal (that is, it has a bulleted list of modes), the copy will have the same mode(s). You can’t choose new ones.")
        ruling("2021-04-16", "The copy will have the same targets as the ability it’s copying unless you choose new ones. You may change any number of the targets, including all of them or none of them. If, for one of the targets, you can’t choose a new legal target, then it remains unchanged (even if the current target is illegal).")
        ruling("2021-04-16", "Activated abilities contain a colon. They’re generally written “[Cost]: [Effect].” Some keyword abilities (such as boast) are activated abilities and will have colons in their reminder text. An activated mana ability is one that produces mana as it resolves, not one that costs mana to activate.")
        ruling("2021-04-16", "Copying abilities doesn’t cause magecraft abilities to trigger.")
    }
}
