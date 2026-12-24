package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PortalMage = card("Portal Mage") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "Flash\n" +
        "When this creature enters during the declare attackers step, you may reselect which player or " +
        "permanent target attacking creature is attacking. (It can't attack its controller or their " +
        "permanents.)"

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        triggerRestriction = Conditions.IsInStep(Step.DECLARE_ATTACKERS, yoursOnly = false)
        val t = target(TargetFilter.AttackingCreature)
        effect = Effects.May(Effects.ReselectAttackDefender(t))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Yongjae Choi"
        imageUri = "https://cards.scryfall.io/normal/front/5/6/56f9677e-739d-499a-a9f3-4152b4b02d8a.jpg?1783935948"
        ruling("2017-08-25", "If an ability targets something controlled by the “defending player” of an attacking creature and the defending player for that creature changes before that ability resolves, the ability won’t resolve because its target has become illegal.")
        ruling("2017-08-25", "You may cast Portal Mage outside of a declare attackers step. If Portal Mage enters the battlefield outside of a declare attackers step, its ability simply doesn’t trigger.")
        ruling("2017-08-25", "Reselecting which player or planeswalker a creature is attacking ignores all requirements, restrictions, and costs associated with attacking.")
        ruling("2017-08-25", "Reselecting which player or planeswalker a creature is attacking doesn’t cause “whenever this creature attacks” abilities to trigger. Notably, the Curses in this set (such as Curse of Vitality) won’t trigger while Portal Mage’s ability is resolving.")
        ruling("2017-08-25", "If you reselect which player or planeswalker an attacking creature is attacking, that creature is still considered to have attacked the player or planeswalker as declared, but it is now attacking the new player or planeswalker.")
    }
}
