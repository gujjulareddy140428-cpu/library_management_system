package com.library.servlet;

import com.library.dao.MemberDao;
import com.library.model.Member;
import com.library.util.Text;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

public class MemberServlet extends BaseServlet {

    private final MemberDao memberDao = new MemberDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if ("new".equals(action)) {
            Member member = new Member();
            member.setJoinedOn(Date.valueOf(LocalDate.now()));
            showForm(request, response, member);
            return;
        }
        if ("edit".equals(action)) {
            try {
                int id = Text.id(request.getParameter("id"), "That member id is not valid.");
                Member member = memberDao.findById(id);
                if (member == null) {
                    flash(request, "That member is not on the register.", "bad");
                    redirect(request, response, "/members");
                    return;
                }
                showForm(request, response, member);
            } catch (IllegalArgumentException ex) {
                flash(request, ex.getMessage(), "bad");
                redirect(request, response, "/members");
            } catch (SQLException ex) {
                flash(request, dbError(ex), "bad");
                redirect(request, response, "/members");
            }
            return;
        }
        list(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("delete".equals(request.getParameter("action"))) {
            try {
                memberDao.delete(Text.id(request.getParameter("id"), "That member id is not valid."));
                flash(request, "Member removed.", "ok");
            } catch (IllegalArgumentException ex) {
                flash(request, ex.getMessage(), "bad");
            } catch (SQLException ex) {
                flash(request, dbError(ex), "bad");
            }
            redirect(request, response, "/members");
            return;
        }

        try {
            Member member = readMember(request, true);
            if (member.getId() == 0) {
                memberDao.insert(member);
                flash(request, "Member added.", "ok");
            } else {
                memberDao.update(member);
                flash(request, "Member updated.", "ok");
            }
            redirect(request, response, "/members");
        } catch (IllegalArgumentException ex) {
            request.setAttribute("error", ex.getMessage());
            showForm(request, response, readMember(request, false));
        } catch (SQLException ex) {
            request.setAttribute("error", dbError(ex));
            showForm(request, response, readMember(request, false));
        }
    }

    private void list(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String query = Text.clean(request.getParameter("q"));
        try {
            request.setAttribute("members", memberDao.search(query));
        } catch (SQLException ex) {
            request.setAttribute("error", dbError(ex));
            request.setAttribute("members", new ArrayList<Member>());
        }
        request.setAttribute("q", query);
        request.setAttribute("pageTitle", "Members");
        request.setAttribute("nav", "members");
        request.getRequestDispatcher("/WEB-INF/views/members.jsp").forward(request, response);
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, Member member)
            throws ServletException, IOException {
        request.setAttribute("member", member);
        if (member.getId() > 0) {
            request.setAttribute("pageTitle", "Edit member");
        } else {
            request.setAttribute("pageTitle", "Add a member");
        }
        request.setAttribute("nav", "members");
        request.getRequestDispatcher("/WEB-INF/views/member-form.jsp").forward(request, response);
    }

    private Member readMember(HttpServletRequest request, boolean strict) {
        Member member = new Member();
        String idRaw = Text.clean(request.getParameter("id"));
        if (idRaw.length() > 0) {
            try {
                member.setId(Integer.parseInt(idRaw));
            } catch (NumberFormatException ex) {
                if (strict) {
                    throw new IllegalArgumentException("That member id is not valid.");
                }
            }
        }
        member.setName(Text.clean(request.getParameter("name")));
        member.setEmail(Text.clean(request.getParameter("email")));
        member.setPhone(Text.clean(request.getParameter("phone")));
        member.setAddress(Text.clean(request.getParameter("address")));

        String joined = Text.clean(request.getParameter("joinedOn"));
        if (joined.length() == 0) {
            member.setJoinedOn(Date.valueOf(LocalDate.now()));
        } else {
            try {
                member.setJoinedOn(Date.valueOf(LocalDate.parse(joined)));
            } catch (DateTimeParseException ex) {
                if (strict) {
                    throw new IllegalArgumentException("Joined date is not a valid date.");
                }
                member.setJoinedOn(Date.valueOf(LocalDate.now()));
            }
        }

        if (!strict) {
            return member;
        }
        if (member.getName().length() == 0) {
            throw new IllegalArgumentException("Name is required.");
        }
        if (member.getName().length() > 100) {
            throw new IllegalArgumentException("Name is too long.");
        }
        if (member.getEmail().length() > 120) {
            throw new IllegalArgumentException("Email is too long.");
        }
        if (member.getEmail().length() > 0) {
            int at = member.getEmail().indexOf('@');
            int dot = member.getEmail().lastIndexOf('.');
            if (at < 1 || dot < at + 2 || dot == member.getEmail().length() - 1) {
                throw new IllegalArgumentException("Email looks incomplete.");
            }
        }
        if (member.getPhone().length() > 20) {
            throw new IllegalArgumentException("Phone is too long.");
        }
        if (member.getPhone().length() > 0) {
            checkPhone(member.getPhone());
        }
        if (member.getAddress().length() > 255) {
            throw new IllegalArgumentException("Address is too long.");
        }
        return member;
    }

    private void checkPhone(String phone) {
        int digits = 0;
        for (int i = 0; i < phone.length(); i++) {
            char c = phone.charAt(i);
            if (c >= '0' && c <= '9') {
                digits++;
            } else if (c != '+' && c != '-' && c != ' ' && c != '(' && c != ')') {
                throw new IllegalArgumentException("Phone should only use digits, spaces, + or -.");
            }
        }
        if (digits < 6) {
            throw new IllegalArgumentException("Phone looks too short.");
        }
    }
}
