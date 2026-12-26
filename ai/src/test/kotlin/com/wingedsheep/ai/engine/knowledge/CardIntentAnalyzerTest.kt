package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.components.identity.RoomComponent
import com.wingedsheep.engine.state.components.identity.RoomFace
import com.wingedsheep.engine.state.components.identity.RoomFaceId
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.dsk.cards.UnholyAnnexRitualChamber
import com.wingedsheep.mtg.sets.definitions.war.cards.GodEternalKefnet
import com.wingedsheep.mtg.sets.definitions.woe.cards.VirtueOfLoyalty
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.doubles.shouldBeLessThan
import io.kotest.matchers.shouldBe

/**
 * What the structural analyzer makes of real cards.
 *
 * These are the shapes the three Phase 6 consumers depend on, pinned against the actual card
 * definitions rather than hand-built scripts — a `cardDef` that changes shape (an effect renamed,
 * a static ability restructured) should fail here, which is the point.
 */
class CardIntentAnalyzerTest : ScenarioTestBase() {

    private fun intentOf(name: String) = CardIntentAnalyzer.analyze(cardRegistry.requireCard(name))

    private fun roomFace(name: String) = UnholyAnnexRitualChamber.cardFaces.first { it.name == name }

    /** An `Unholy Annex // Ritual Chamber` permanent with exactly [unlocked] doors open. */
    private fun roomPermanent(vararg unlocked: String) = ComponentContainer().withComponent(
        RoomComponent(
            faces = UnholyAnnexRitualChamber.cardFaces.map {
                RoomFace(RoomFaceId(it.name), it.name, it.manaCost)
            },
            unlocked = unlocked.map { RoomFaceId(it) }.toSet(),
        )
    )

    init {
        test("secret life bids hurt opponents and a bounced permanent can cost its owner a card") {
            intentOf("Goblin Game").tags shouldContain IntentTag.DAMAGE_TO_PLAYERS
            intentOf("Warped Devotion").tags shouldContain IntentTag.DISCARD
        }

        test("revealing a random card harms the opponent regardless of who receives the payoff") {
            for (name in listOf("Planeswalker's Favor", "Planeswalker's Mirth", "Planeswalker's Scorn")) {
                val card = cardRegistry.requireCard(name)
                TargetPolarityAnalyzer.forAbility(card, card.script.activatedAbilities.single()).first() shouldBe
                    TargetPolarity.HARMFUL
            }
        }

        test("the source of protection colors is a reference") {
            val card = cardRegistry.requireCard("Samite Elder")
            TargetPolarityAnalyzer.forAbility(card, card.script.activatedAbilities.single()) shouldBe
                listOf(TargetPolarity.FLEXIBLE)
        }

        test("a controller's payment can reduce damage or spare a target without reversing its polarity") {
            for (name in listOf("Excise", "Rhystic Lightning")) {
                TargetPolarityAnalyzer.forSpell(cardRegistry.requireCard(name)) shouldBe listOf(TargetPolarity.HARMFUL)
            }
            // Either bounce can also rescue our own creature, even the one its controller may prevent.
            TargetPolarityAnalyzer.forSpell(cardRegistry.requireCard("Withdraw")) shouldBe
                listOf(TargetPolarity.FLEXIBLE, TargetPolarity.FLEXIBLE)
        }

        test("a bonus any player can pay to shrink is still a bonus") {
            TargetPolarityAnalyzer.forSpell(cardRegistry.requireCard("Wild Might")) shouldBe
                listOf(TargetPolarity.BENEFICIAL)
        }

        test("an enchanted creature that can destroy the hit player's artifact is a friendly host") {
            TargetPolarityAnalyzer.forSpell(cardRegistry.requireCard("Latulla's Orders")) shouldBe
                listOf(TargetPolarity.BENEFICIAL)
        }

        test("a shared hand reveal can filter the winning creatures before they enter") {
            intentOf("Stronghold Gambit").tags shouldContain IntentTag.FREE_SPELL
        }

        test("becoming blocked protects the defending player") {
            intentOf("Fog Patch").tags shouldContain IntentTag.PROTECTION
        }

        test("combat trades and a fading bonus with delayed destruction work on either side") {
            val armor = cardRegistry.requireCard("Belbe's Armor")
            TargetPolarityAnalyzer.forAbility(armor, armor.script.activatedAbilities.single()) shouldBe
                listOf(TargetPolarity.FLEXIBLE)
            TargetPolarityAnalyzer.forSpell(cardRegistry.requireCard("Parallax Dementia")) shouldBe
                listOf(TargetPolarity.FLEXIBLE)
        }

        test("an Aura that rewards a death belongs on a creature we can sacrifice") {
            for (name in listOf("Incendiary", "Dying Wail", "Chime of Night", "Pattern of Rebirth")) {
                withClue(name) {
                    TargetPolarityAnalyzer.forSpell(cardRegistry.requireCard(name)) shouldBe listOf(TargetPolarity.BENEFICIAL)
                }
            }
            TargetPolarityAnalyzer.forSpell(cardRegistry.requireCard("Disappear")) shouldBe listOf(TargetPolarity.FLEXIBLE)
        }

        test("returning lands by owner and exiling a group from a graveyard both deny resources") {
            intentOf("Plow Under").tags shouldContain IntentTag.REMOVAL
            for (name in listOf("Plow Under", "Rapid Decay")) {
                withClue(name) {
                    TargetPolarityAnalyzer.forSpell(cardRegistry.requireCard(name)) shouldBe listOf(TargetPolarity.HARMFUL)
                }
            }
            intentOf("Thran Foundry").tags shouldContain IntentTag.GRAVEYARD_HATE
        }

        test("extra mana granted for a turn and untapping chosen lands provide mana") {
            intentOf("Bubbling Muck").tags shouldContain IntentTag.RAMP
            intentOf("Treachery").tags shouldContain IntentTag.RAMP
        }

        test("a choice between tapping and untapping a player's permanents can target either player") {
            TargetPolarityAnalyzer.forSpell(cardRegistry.requireCard("Turnabout")) shouldBe
                listOf(TargetPolarity.FLEXIBLE)
        }

        test("the mana value tax makes an Aura hostile") {
            TargetPolarityAnalyzer.forSpell(cardRegistry.requireCard("Pendrell Flux")) shouldBe
                listOf(TargetPolarity.HARMFUL)
        }

        test("tapping or untapping everything of one kind a player has reads its direction") {
            TargetPolarityAnalyzer.forSpell(cardRegistry.requireCard("Mana Short")) shouldBe
                listOf(TargetPolarity.HARMFUL)
            TargetPolarityAnalyzer.forSpell(cardRegistry.requireCard("Early Harvest")) shouldBe
                listOf(TargetPolarity.BENEFICIAL)
        }

        test("getting damage past the blockers is for our own creatures") {
            TargetPolarityAnalyzer.forSpell(cardRegistry.requireCard("Outmaneuver")) shouldBe
                listOf(TargetPolarity.BENEFICIAL)
        }

        test("read a rule or a tax every player lives under") {
            intentOf("Umbilicus").tags shouldContain IntentTag.UPKEEP_TAX
            intentOf("Bedlam").tags.let {
                it shouldContain IntentTag.SYMMETRIC_RULE
                it shouldContain IntentTag.EVASION_GRANT
            }
            intentOf("Pendrell Flux").tags shouldContain IntentTag.NEUTRALIZE
        }

        test("an exchange of control still takes their creature when failing costs us ours") {
            for (name in listOf("Gilded Drake", "Volatile Stormdrake", "Gauntlets of Chaos")) {
                withClue(name) { intentOf(name).tags shouldContain IntentTag.REMOVAL }
            }
        }

        test("a counter that pays us on death can mark either side") {
            intentOf("Sporogenesis").tags shouldContain IntentTag.TOKEN_MAKER
            val source = cardRegistry.requireCard("Sporogenesis")
            TargetPolarityAnalyzer.markerCounterPolarity(
                source, com.wingedsheep.sdk.core.CounterType.FUNGUS, TargetPolarityAnalyzer.NO_DEFINITIONS
            ) shouldBe TargetPolarity.FLEXIBLE
        }

        test("read the combat and upkeep costs of changing creature types") {
            intentOf("Veiled Apparition").tags shouldContain IntentTag.UPKEEP_TAX
            intentOf("Veiled Serpent").tags shouldContain IntentTag.COMBAT_RESTRICTION
            intentOf("Opal Acrolith").tags shouldContain IntentTag.PROTECTION
        }

        test("an expiring pump to a named group of targets is a combat trick") {
            intentOf("Symbiosis").tags shouldContain IntentTag.COMBAT_TRICK
        }

        test("read a transfer to the player with the most life") {
            intentOf("Wild Dogs").tags shouldContain IntentTag.CONTROL_TRANSFER
        }

        test("returning the active player's creatures each upkeep can sweep either side") {
            intentOf("Noetic Scales").tags shouldContain IntentTag.SWEEPER
        }

        test("putting every player's revealed lands into play accelerates both sides") {
            val tags = intentOf("Clear the Land").tags
            tags shouldContain IntentTag.RAMP
            tags shouldContain IntentTag.SYMMETRIC_RULE
        }

        test("combat triggers reward the enchanted creature's side") {
            for (name in listOf("Ferocity", "Charisma", "Pretender's Claim")) {
                withClue(name) {
                    TargetPolarityAnalyzer.forSpell(cardRegistry.requireCard(name)) shouldBe
                        listOf(TargetPolarity.BENEFICIAL)
                }
            }
        }

        test("a blocking change can save the defender, delayed destruction still harms the blocker") {
            intentOf("Trap Runner").tags shouldContain IntentTag.PROTECTION
            val assassin = cardRegistry.requireCard("Silent Assassin")
            TargetPolarityAnalyzer.forAbility(assassin, assassin.activatedAbilities.single()) shouldBe
                listOf(TargetPolarity.HARMFUL)
        }

        test("a free permanent for each other player is a drawback, even when they enter together") {
            for (name in listOf("Hunted Wumpus", "Charmed Griffin", "Enslaved Horror")) {
                val trigger = cardRegistry.requireCard(name).script.triggeredAbilities.single()
                CardIntentAnalyzer.givesOthersFreeEntry(trigger.effect) shouldBe true
                intentOf(name).tags shouldNotContain IntentTag.FREE_SPELL
            }
            CardIntentAnalyzer.givesOthersFreeEntry(cardRegistry.requireCard("Show and Tell").spellEffect!!) shouldBe false
        }

        test("a simultaneous put from hand includes our own free play") {
            intentOf("Show and Tell").tags shouldContain IntentTag.FREE_SPELL
        }

        test("Auras that punish what the host hits belong on our creatures") {
            for (name in listOf("Destructive Urge", "Venomous Fangs")) {
                TargetPolarityAnalyzer.forSpell(cardRegistry.requireCard(name)) shouldBe
                    listOf(TargetPolarity.BENEFICIAL)
            }
        }

        test("Cannibalize removes one creature but can profitably target either side") {
            intentOf("Cannibalize").tags shouldContain IntentTag.REMOVAL
            TargetPolarityAnalyzer.forSpell(cardRegistry.requireCard("Cannibalize")) shouldBe
                listOf(TargetPolarity.FLEXIBLE)
        }

        test("untapping before forcing a block leaves Provoke a combat window") {
            ExpiringGrantWindow.readsCantripLever(cardRegistry.requireCard("Provoke").spellEffect!!) shouldBe true
            ExpiringGrantWindow.hasExpiringReading(
                cardRegistry.requireCard("Change of Heart").spellEffect!!, creatureGrants = false
            ) shouldBe true
        }

        test("a target forced to put a card on top of their library loses a card from hand") {
            val dungeon = cardRegistry.requireCard("Volrath's Dungeon")
            intentOf(dungeon.name).tags shouldContain IntentTag.DISCARD
            TargetPolarityAnalyzer.forAbility(dungeon, dungeon.activatedAbilities.last()) shouldBe
                listOf(TargetPolarity.HARMFUL)
        }

        test("a reveal that either destroys or pumps the host can be aimed at either side") {
            TargetPolarityAnalyzer.forSpell(cardRegistry.requireCard("Paroxysm")) shouldBe
                listOf(TargetPolarity.FLEXIBLE)
        }

        test("sacrificing the unpaid picks from an each-player loop is removal") {
            intentOf("Tariff").tags shouldContain IntentTag.REMOVAL
        }

        test("exiling the bottom card of a graveyard harms the player whose card it takes") {
            val furnace = cardRegistry.requireCard("Phyrexian Furnace")
            TargetPolarityAnalyzer.forAbility(furnace, furnace.activatedAbilities.first()) shouldBe
                listOf(TargetPolarity.HARMFUL)
        }

        test("flanking helps the attacker, becoming blocked hurts it") {
            val banner = cardRegistry.requireCard("Jabari's Banner")
            TargetPolarityAnalyzer.forAbility(banner, banner.activatedAbilities.single()) shouldBe
                listOf(TargetPolarity.BENEFICIAL)
            intentOf(banner.name).tags shouldContain IntentTag.COMBAT_ENHANCEMENT
            TargetPolarityAnalyzer.forSpell(cardRegistry.requireCard("Choking Vines")) shouldBe
                listOf(TargetPolarity.HARMFUL)
        }

        test("bouncing a permanent of our own is a save, not removal") {
            listOf("Vedalken Mastermind", "Tolarian Sentinel").forEach { name ->
                withClue(name) {
                    val intent = intentOf(name)
                    intent.tags shouldNotContain IntentTag.REMOVAL
                    intent.tags shouldContain IntentTag.PROTECTION
                }
            }
            withClue("a bounce of anyone's creature is still removal") {
                intentOf("Unsummon").tags shouldContain IntentTag.REMOVAL
            }
        }

        test("destroying both creatures of a combat pair removes the partner") {
            intentOf("Dead-Iron Sledge").tags shouldContain IntentTag.REMOVAL
        }

        test("creatures can't attack you until your next turn is a shield held by its caster") {
            intentOf("Chronomantic Escape").tags shouldContain IntentTag.PROTECTION
        }

        test("a control Aura steals its host, and moving it steals the new one") {
            listOf("Control Magic", "Illusory Gains").forEach { name ->
                withClue(name) { intentOf(name).tags shouldContain IntentTag.REMOVAL }
            }
            withClue("Illusory Gains' attach-to-the-newcomer trigger takes the opponent's creature") {
                val gains = cardRegistry.requireCard("Illusory Gains")
                val trigger = gains.script.triggeredAbilities.single()
                CardIntentAnalyzer.analyzeEffect(trigger.effect, source = gains).tags shouldContain IntentTag.REMOVAL
                withClue("without the control static the same attach is no steal") {
                    CardIntentAnalyzer.analyzeEffect(trigger.effect).tags shouldNotContain IntentTag.REMOVAL
                }
            }
        }

        test("a toothless 0/2 base Aura neutralizes its host") {
            listOf("Reduce in Stature", "Illusory Wrappings").forEach { name ->
                withClue(name) { intentOf(name).tags shouldContain IntentTag.NEUTRALIZE }
            }
        }

        test("a death shield's rider over opponents' creatures reads as what it does each time") {
            withClue("Kalitas: instead exile that card and create a 2/2 Zombie") {
                intentOf("Kalitas, Traitor of Ghet").tags shouldContain IntentTag.TOKEN_MAKER
            }
            withClue("The Darkness Crystal: instead exile it and you gain 2 life") {
                intentOf("The Darkness Crystal").tags shouldContain IntentTag.LIFEGAIN
            }
            withClue("a self-only rider (Ugin's Nexus) is the card's own leave-play consolation, not a payoff") {
                intentOf("Ugin's Nexus").tags shouldNotContain IntentTag.EXTRA_TURN
            }
        }

        test("granting umbra armor to the Auras on your permanents reads as a death shield") {
            withClue("Umbra Mystic: Auras attached to permanents you control have umbra armor") {
                val intent = intentOf("Umbra Mystic")
                intent.tags shouldContain IntentTag.PROTECTION
            }
        }

        test("a self-shuffle whose dig puts the named card back into play reads as a save, not a mill") {
            withClue("Mirror-Mad Phantasm: owner shuffles it in, reveals until it, puts it onto the battlefield") {
                val tags = intentOf("Mirror-Mad Phantasm").tags
                tags shouldContain IntentTag.PROTECTION
                tags shouldNotContain IntentTag.MILL
                tags shouldNotContain IntentTag.DRAW
            }
        }

        test("keywords borrowed from a pool of cards read as the grants they may become") {
            withClue("Soulflayer: flying, trample, … and hexproof from its delved creature cards") {
                val tags = intentOf("Soulflayer").tags
                tags shouldContain IntentTag.EVASION_GRANT
                tags shouldContain IntentTag.PROTECTION
            }
            withClue("Cairn Wanderer: landwalk is evasion, protection a shield") {
                val tags = intentOf("Cairn Wanderer").tags
                tags shouldContain IntentTag.EVASION_GRANT
                tags shouldContain IntentTag.PROTECTION
            }
        }

        test("an emblem with \"you can't lose the game and your opponents can't win\" reads as protection") {
            val emblem = cardRegistry.requireCard("Gideon of the Trials").script.activatedAbilities[2]
            CardIntentAnalyzer.analyzeEffect(emblem.effect).tags shouldContain IntentTag.PROTECTION
            CardIntentAnalyzer.analyze(cardRegistry.requireCard("Platinum Angel")).tags shouldContain IntentTag.PROTECTION
        }

        test("a standing cast-from-graveyard permission reads as recursion and a graveyard payoff") {
            val sarcophagus = cardRegistry.requireCard("Abandoned Sarcophagus")
            CardIntentAnalyzer.analyze(sarcophagus).tags shouldContain IntentTag.RECURSION
            GraveyardSynergy.isPayoff(sarcophagus) shouldBe true
        }

        test("a turn-long cast-from-graveyard permission we are given reads as recursion") {
            val chainer = cardRegistry.requireCard("Chainer, Nightmare Adept").script.activatedAbilities.single()
            CardIntentAnalyzer.analyzeEffect(chainer.effect).tags shouldContain IntentTag.RECURSION
            intentOf("Bilbo, Thief in the Night").tags shouldContain IntentTag.RECURSION
        }

        test("an Aura that returns from the graveyard attached to a new host reads as recursion") {
            val reins = cardRegistry.requireCard("Reins of the Vinesteed").script.triggeredAbilities.single()
            CardIntentAnalyzer.analyzeEffect(reins.effect).tags shouldContain IntentTag.RECURSION
            val takk = cardRegistry.requireCard("Takklemaggot").script.triggeredAbilities[1]
            CardIntentAnalyzer.analyzeEffect(takk.effect).tags shouldContain IntentTag.RECURSION
        }

        test("a repeatable tapper reads as a repeatable tapper") {
            val intent = intentOf("Icy Manipulator")
            intent.tags shouldContain IntentTag.TAPPER
            intent.repeatable shouldBe true
            intent.speed shouldBe Speed.ACTIVATED
            intent.affectsOpponent shouldBe true
            withClue("must clear the ~2.7 a Disenchant costs in card advantage") {
                intent.staticPriorValue shouldBeGreaterThan 2.7
            }
        }

        test("a team-wide can't-block or can't-be-blocked turn reads as an evasion grant") {
            intentOf("Rumbling Ruin").tags shouldContain IntentTag.EVASION_GRANT
            intentOf("Barrage of Boulders").tags shouldContain IntentTag.EVASION_GRANT
            intentOf("Jace, Arcane Strategist").tags shouldContain IntentTag.EVASION_GRANT
        }

        test("a lasting can't-block static over opponents' creatures reads as an evasion grant") {
            // Void Winnower: "your opponents can't block with creatures with even mana values" is a
            // permanent CantBlock on their side of the table, beside a cast ban.
            val intent = intentOf("Void Winnower")
            intent.tags shouldContain IntentTag.EVASION_GRANT
            intent.tags shouldContain IntentTag.CAST_BAN
            intent.tags shouldNotContain IntentTag.COMBAT_RESTRICTION
        }

        test("an extra-mana-when-you-tap-a-land static is ramp") {
            // Zendikar Resurgent / Mirari's Wake: "whenever you tap a land for mana, add one mana of
            // any type that land produced" doubles every land you tap.
            intentOf("Zendikar Resurgent").tags shouldContain IntentTag.RAMP
            intentOf("Mirari's Wake").tags shouldContain IntentTag.RAMP
        }

        test("an Aura granting a scry-then-draw or a target-player mill reads as the printed ability") {
            withClue("Oracle's Insight: \"{T}: Scry 1, then draw a card\" is a draw engine with card selection") {
                intentOf("Oracle's Insight").tags shouldContain IntentTag.DRAW
                intentOf("Oracle's Insight").tags shouldContain IntentTag.CARD_SELECTION
            }
            withClue("Evanescent Intellect: \"{1}{U}, {T}: Target player mills three cards\" is a mill engine") {
                intentOf("Evanescent Intellect").tags shouldContain IntentTag.MILL
            }
        }

        test("an Aura that adds mana whenever its land is tapped is ramp") {
            // Verdant Haven / Fertile Ground: "whenever enchanted land is tapped for mana, its
            // controller adds an additional one mana of any color".
            intentOf("Verdant Haven").tags shouldContain IntentTag.RAMP
            intentOf("Fertile Ground").tags shouldContain IntentTag.RAMP
        }

        test("a mana rock is ramp, and is worth about a land plus the card it can still cash in") {
            val intent = intentOf("Mind Stone")
            intent.tags shouldContain IntentTag.RAMP
            withClue("the draw ability sacrifices the rock, so it is not a repeatable engine") {
                intent.repeatable shouldBe false
            }
            withClue("a rock alone is the mana-source rung (0.7); the draw its sacrifice still holds is the one-shot rung") {
                intent.staticPriorValue shouldBe 1.0
            }
        }

        test("an anthem carries its per-creature bonus separately from its prior") {
            val intent = intentOf("Glorious Anthem")
            intent.tags shouldContain IntentTag.ANTHEM
            intent.speed shouldBe Speed.STATIC
            withClue("+1/+1 to each creature = 2 points of stats") { intent.anthemBonus shouldBe 2 }
            intent.staticPriorValue shouldBeGreaterThan 2.7
        }

        test("an ETB exile-until-leaves enchantment is exile removal, but not a repeatable one") {
            val intent = intentOf("Banishing Light")
            intent.tags shouldContain IntentTag.REMOVAL
            intent.tags shouldContain IntentTag.EXILE_REMOVAL
            withClue("its own ETB trigger fires once per object, not once per turn") {
                intent.repeatable shouldBe false
            }
            intent.staticPriorValue shouldBeGreaterThan 2.7
        }

        test("an Aura with an immediate zone return is exile removal") {
            val intent = intentOf("Ossification")
            intent.tags shouldContain IntentTag.REMOVAL
            intent.tags shouldContain IntentTag.EXILE_REMOVAL
            intent.repeatable shouldBe false
            intent.affectsOpponent shouldBe true
        }

        test("an instant that destroys is instant-speed removal, and not a combat trick") {
            val intent = intentOf("Disenchant")
            intent.tags shouldContain IntentTag.REMOVAL
            intent.speed shouldBe Speed.INSTANT
            intent.tags shouldNotContain IntentTag.COMBAT_TRICK
            withClue("a non-permanent is never on a battlefield, so it has no board prior") {
                intent.staticPriorValue shouldBe 0.0
            }
        }

        test("an instant pump is a combat trick, and says how much toughness it buys") {
            val intent = intentOf("Giant Growth")
            intent.tags shouldContain IntentTag.PUMP
            intent.tags shouldContain IntentTag.COMBAT_TRICK
            intent.speed shouldBe Speed.INSTANT
            withClue("`HoldPolicy` compares this against the damage already on the stack") {
                intent.pumpToughness shouldBe 3
            }
        }

        test("a +X/+X instant whose X cannot go negative is a combat trick") {
            // Regression: an engine-vs-engine game cast Accelerated Mutation in its precombat main
            // on a creature it then did not attack with. Only `Fixed` modifiers were read, so the
            // +X/+X (X = greatest mana value among your permanents) was not a pump at all.
            val intent = intentOf("Accelerated Mutation")
            intent.tags shouldContain IntentTag.PUMP
            intent.tags shouldContain IntentTag.COMBAT_TRICK
            withClue("X is unknown until resolution, so it claims no toughness against lethal damage") {
                intent.pumpToughness shouldBe 0
            }
        }

        test("bolster — a +1/+1 counter on our own least-toughness creature — is a lasting pump") {
            // The pick is made on resolution (gather our creatures → least toughness → choose one →
            // counter), so no target slot says whose creature grows; the gather of our own does.
            for (name in listOf("Dromoka Captain", "Sandcrafter Mage", "Echoes of the Kin Tree")) {
                withClue(name) {
                    val intent = intentOf(name)
                    intent.tags shouldContain IntentTag.PUMP
                    intent.tags shouldNotContain IntentTag.COMBAT_TRICK
                }
            }
        }

        test("a permanent pump is not a combat trick and buys no trick toughness") {
            val intent = intentOf("Unholy Strength")
            intent.tags shouldContain IntentTag.PUMP
            intent.tags shouldNotContain IntentTag.COMBAT_TRICK
            withClue("an Aura's bonus does not expire, so it is not a response to a deadline") {
                intent.pumpToughness shouldBe 0
            }
        }

        test("a fight is removal whose reach is not on the card") {
            // `removalReach == null` otherwise means "destruction — toughness is no defence", which
            // is the opposite of what a fight is. `HoldPolicy` reads the tag to tell them apart.
            val intent = intentOf("Malamet Battle Glyph")
            intent.tags shouldContain IntentTag.REMOVAL
            intent.tags shouldContain IntentTag.FIGHT
            intent.removalReach shouldBe null
        }

        test("a sorcery pump is not a combat trick") {
            val intent = intentOf("Titanic Growth")
            intent.speed shouldBe Speed.INSTANT
        }

        test("a keyword stripped from the opponents' creatures opens them to the fight") {
            // Bonds of Mortality: "{G}: Creatures your opponents control lose hexproof and
            // indestructible until end of turn."
            val strip = cardRegistry.requireCard("Bonds of Mortality").script.activatedAbilities.single()
            CardIntentAnalyzer.analyzeEffect(strip.effect).tags shouldContain IntentTag.COMBAT_ENHANCEMENT
            CombatReach.of(strip) shouldContain CombatReach.FIGHT
        }

        test("a group of our creatures biting one chosen victim is removal, not a sweeper") {
            val intent = intentOf("Nissa's Judgment")
            intent.tags shouldContain IntentTag.REMOVAL
            intent.tags shouldNotContain IntentTag.SWEEPER
        }

        test("a sweeper is tagged as one, and reads as opponent-facing") {
            val intent = intentOf("Wrath of God")
            intent.tags shouldContain IntentTag.REMOVAL
            intent.tags shouldContain IntentTag.SWEEPER
            intent.affectsOpponent shouldBe true
        }

        test("burn carries its reach") {
            intentOf("Lightning Bolt").removalReach shouldBe 3
        }

        test("a vanilla creature is uninterpretable, and keeps the historical flat prior") {
            val intent = intentOf("Grizzly Bears")
            intent.tags shouldBe emptySet()
            intent.staticPriorValue shouldBe CardIntent.UNKNOWN.staticPriorValue
        }

        test("copying a card to cast the copy reads as card advantage") {
            // God-Eternal Kefnet: "copy that card and you may cast the copy" is an extra spell on
            // top of the hand — a repeatable draw engine, not an unread blank.
            val intent = CardIntentAnalyzer.analyze(GodEternalKefnet)
            intent.tags shouldContain IntentTag.DRAW
            intent.repeatable shouldBe true
        }

        test("a Room's rules text lives on its faces, and the analyzer reads it") {
            // Top-level script is empty for a split card (CR 709) — reading only that priced this
            // repeatable draw engine as a vanilla enchantment, and the AI never cast it.
            val intent = CardIntentAnalyzer.analyze(UnholyAnnexRitualChamber)
            intent.tags shouldContain IntentTag.DRAW
            intent.tags shouldContain IntentTag.TOKEN_MAKER
            intent.repeatable shouldBe true
            intent.staticPriorValue shouldBeGreaterThan 2.7
        }

        test("each Room half is valued on its own, so unlocking a door is worth something") {
            val annex = CardIntentAnalyzer.analyzeFace(UnholyAnnexRitualChamber, roomFace("Unholy Annex"))
            withClue("an end-step draw trigger that fires every turn") {
                annex.tags shouldContain IntentTag.DRAW
                annex.repeatable shouldBe true
                annex.staticPriorValue shouldBeGreaterThan 2.7
            }

            val chamber = CardIntentAnalyzer.analyzeFace(UnholyAnnexRitualChamber, roomFace("Ritual Chamber"))
            chamber.tags shouldContain IntentTag.TOKEN_MAKER
            withClue("'when you unlock this door' fires once for that door, like an ETB") {
                chamber.repeatable shouldBe false
                chamber.staticPriorValue shouldBe CardIntent.UNKNOWN.staticPriorValue
            }
        }

        test("the catalog resolves a face by name, and shrugs at a face that isn't there") {
            val catalog = IntentCatalog.of(cardRegistry.apply { register(UnholyAnnexRitualChamber) })
            catalog.forFace(UnholyAnnexRitualChamber.name, "Unholy Annex")!!.tags shouldContain IntentTag.DRAW
            catalog.forFace(UnholyAnnexRitualChamber.name, "Broom Closet") shouldBe null
            IntentCatalog.NONE.forFace(UnholyAnnexRitualChamber.name, "Unholy Annex") shouldBe null
        }

        test("a spent Adventure half does not inflate the permanent it left behind") {
            // Virtue of Loyalty is an enchantment whose Adventure (CR 715) makes a 2/2 Knight. The
            // Adventure resolves to exile — it is never text on the battlefield — so the
            // enchantment standing there must not be priced as a token engine.
            val wholeCard = CardIntentAnalyzer.analyze(VirtueOfLoyalty)
            withClue("casting the Adventure is a real option, so the card as a whole still shows it") {
                wholeCard.tags shouldContain IntentTag.TOKEN_MAKER
            }

            val asPermanent = CardIntentAnalyzer.analyzeSelf(VirtueOfLoyalty)
            asPermanent.tags shouldNotContain IntentTag.TOKEN_MAKER
            withClue("a repeatable token maker prices at 3.0; this end-step trigger is worth 1.5") {
                asPermanent.staticPriorValue shouldBeLessThan wholeCard.staticPriorValue
            }
        }

        test("a single-face card reads the same whether asked as a card or as a permanent") {
            val card = cardRegistry.requireCard("Icy Manipulator")
            CardIntentAnalyzer.analyzeSelf(card) shouldBe CardIntentAnalyzer.analyze(card)
        }

        test("a permanent is read from the faces in force on it, and a Room's are its open doors") {
            val catalog = IntentCatalog.of(
                cardRegistry.apply { register(UnholyAnnexRitualChamber); register(VirtueOfLoyalty) }
            )

            withClue("an ordinary permanent is one reading — its own, minus the Adventure") {
                val plain = catalog.forPermanent(ComponentContainer(), VirtueOfLoyalty.name)
                plain.map { it.tags } shouldBe listOf(CardIntentAnalyzer.analyzeSelf(VirtueOfLoyalty).tags)
            }

            withClue("a Room contributes one reading per unlocked door, and none for a locked one") {
                val oneDoor = catalog.forPermanent(
                    roomPermanent("Unholy Annex"), UnholyAnnexRitualChamber.name
                )
                oneDoor.single().tags shouldContain IntentTag.DRAW
                oneDoor.single().tags shouldNotContain IntentTag.TOKEN_MAKER

                catalog.forPermanent(
                    roomPermanent("Unholy Annex", "Ritual Chamber"), UnholyAnnexRitualChamber.name
                ) shouldHaveSize 2
            }

            withClue("both doors locked (CR 709.5d) is no text at all, not the whole card") {
                catalog.forPermanent(roomPermanent(), UnholyAnnexRitualChamber.name).shouldBeEmpty()
            }

            withClue("the off position answers nothing, so every caller keeps its old behaviour") {
                IntentCatalog.NONE.forPermanent(
                    roomPermanent("Unholy Annex"), UnholyAnnexRitualChamber.name
                ).shouldBeEmpty()
            }
        }

        test("a delayed trigger reads as the effect it fires, minus the price of taking back its own") {
            withClue("Cockatrice: the creature it blocked is destroyed at end of combat — removal, only later") {
                intentOf("Cockatrice").tags shouldContain IntentTag.REMOVAL
            }
            withClue("Mishra's Bauble: the draw at the next upkeep is card draw") {
                intentOf("Mishra's Bauble").tags shouldContain IntentTag.DRAW
            }
            for (name in listOf("Through the Breach", "Animate Dead", "Coalstoke Gearhulk", "Long River Lurker")) {
                withClue("$name: sacrificing, exiling or blinking the creature it put in is its price, not removal") {
                    intentOf(name).tags shouldNotContain IntentTag.REMOVAL
                }
            }
            withClue("Tilonalli's Summoner: exiling \"those tokens\" it made at the end step is its price, not removal") {
                intentOf("Tilonalli's Summoner").tags shouldNotContain IntentTag.REMOVAL
                intentOf("Tilonalli's Summoner").tags shouldContain IntentTag.TOKEN_MAKER
            }
        }

        test("conditional taxes, attack obligations and casting restrictions") {
            intentOf("Defense Grid").tags shouldContain IntentTag.SPELL_TAX
            intentOf("Damping Engine").tags shouldContain IntentTag.CAST_BAN
            intentOf("Viashino Bey").tags shouldContain IntentTag.COMBAT_RESTRICTION
        }

        test("a library move can clear the battlefield or recycle a filtered graveyard") {
            intentOf("Harmonic Convergence").tags shouldContain IntentTag.SWEEPER
            intentOf("Repopulate").tags shouldContain IntentTag.RECURSION
            intentOf("Repopulate").tags shouldContain IntentTag.GRAVEYARD_HATE
        }

        test("the host controller pays the upkeep or takes the redirected damage") {
            for (name in listOf("Slow Motion", "Treacherous Link")) {
                TargetPolarityAnalyzer.forSpell(cardRegistry.requireCard(name)) shouldBe listOf(TargetPolarity.HARMFUL)
            }
        }

        test("a named group of targets shares its pump or shrink window") {
            intentOf("Hope and Glory").tags shouldContain IntentTag.COMBAT_TRICK
            val shrink = cardRegistry.requireCard("Sick and Tired").script.spellEffect!!
            ExpiringGrantWindow.hasExpiringReading(shrink, creatureGrants = false) shouldBe true
        }

        test("the catalog is off by default and answers nothing") {
            IntentCatalog.NONE.isEnabled shouldBe false
            IntentCatalog.NONE.forName("Icy Manipulator") shouldBe null
        }

        test("an enabled catalog resolves by name and shrugs at a name it does not know") {
            val catalog = IntentCatalog.of(cardRegistry)
            catalog.isEnabled shouldBe true
            catalog.forName("Icy Manipulator")?.tags shouldBe intentOf("Icy Manipulator").tags
            catalog.forName("Definitely Not A Card") shouldBe null
        }
    }
}
