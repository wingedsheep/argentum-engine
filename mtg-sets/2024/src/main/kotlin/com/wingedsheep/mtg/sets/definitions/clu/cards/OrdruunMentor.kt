package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mentor
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OrdruunMentor = card("Ordruun Mentor") {
    manaCost = "{2}{R/W}"
    colorIdentity = "RW"
    typeLine = "Creature — Minotaur Soldier"
    power = 3
    toughness = 2
    oracleText = "Mentor (Whenever this creature attacks, put a +1/+1 counter on target attacking creature with lesser power.)\n" +
        "Whenever you attack a player, target creature that's attacking that player gains first strike until end of turn."

    mentor()

    triggeredAbility {
        trigger = Triggers.you.attacksAPlayer()
        val t = target(TargetFilter(GameObjectFilter.Creature.attackingPlayer(EffectTarget.PlayerRef(Player.TriggeringPlayer))))
        effect = Effects.GrantKeyword(Keyword.FIRST_STRIKE, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "39"
        artist = "Loïc Canavaggia"
        flavorText = "The recruits had a lot to learn. Luckily, she had a lot to teach."
        imageUri = "https://cards.scryfall.io/normal/front/7/8/78413e47-f3e3-483a-b6c7-0cf0200a8c9c.jpg?1783912573"
        ruling("2024-02-02", "If the target creature's power is no longer less than the attacking creature's power as the ability resolves, mentor doesn't add a +1/+1 counter. For example, if two 3/3 creatures with mentor attack and both mentor triggers target the same 2/2 creature, the first to resolve puts a +1/+1 counter on it and the second does nothing.")
        ruling("2024-02-02", "If the creature with mentor leaves the battlefield with the mentor ability on the stack, use its power as that creature last existed on the battlefield to determine whether the target creature has lesser power.")
        ruling("2024-02-02", "Mentor compares the power of the creature with mentor with that of the target creature at two different times: once as the triggered ability is put onto the stack, and once as the triggered ability resolves. If you wish to raise a creature's power so its mentor ability can target a bigger creature, the last chance you have to do so is during the beginning of combat step.")
    }
}
